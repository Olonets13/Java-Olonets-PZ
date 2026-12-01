package ua.olonets.order.app;

import ua.olonets.order.concurrency.OrderDispatcher;
import ua.olonets.order.model.Clothing;
import ua.olonets.order.model.Electronics;
import ua.olonets.order.model.Order;
import ua.olonets.order.model.OrderStatus;
import ua.olonets.order.model.Product;
import ua.olonets.order.processing.OrderProcessor;
import ua.olonets.order.processing.Orders;
import ua.olonets.order.processing.ProcessingResult;
import ua.olonets.order.processing.ProductTypeMismatchException;
import ua.olonets.order.storage.OrderStorage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Контроль доступу модулів: цей рядок НЕ скомпілюється, бо пакет internal не експортується з order.processing:
// import ua.olonets.order.processing.internal.DiscountPolicy;
// error: package ua.olonets.order.processing.internal is not visible

/**
 * Демонстрація роботи системи. Аргумент (необов'язковий) — seed для JavaFaker,
 * щоб отримати однакові дані при повторному запуску.
 */
public class Main {

    private static final int ORDERS_PER_TYPE = 6;
    private static final int WORKER_THREADS = 4;

    public static void main(String[] args) throws InterruptedException {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : System.currentTimeMillis();
        OrderGenerator generator = new OrderGenerator(seed);

        // ---------- 1. Генерація: JavaFaker + Builder, посилання на методи як Supplier ----------
        List<Order<Electronics>> electronics = generator.orders(ORDERS_PER_TYPE, generator::randomElectronics);
        List<Order<Clothing>> clothing = generator.orders(ORDERS_PER_TYPE, generator::randomClothing);
        clothing.add(generator.invalidOrderFor(generator.randomClothing())); // одне некоректне замовлення

        section("1. Згенеровано товари (JavaFaker + @Builder), seed = " + seed);
        System.out.println("  Приклад: " + electronics.get(0).getProduct());
        System.out.println("  Приклад: " + clothing.get(0).getProduct());

        // ---------- 2. Збереження з двох потоків одночасно (лямбда-вирази як Runnable) ----------
        section("2. Збереження у сховище з двох потоків");
        OrderStorage<Product> storage = new OrderStorage<>();
        Runnable saveElectronics = () -> electronics.forEach(storage::save);
        Runnable saveClothing = () -> clothing.forEach(storage::save);
        Thread electronicsSaver = new Thread(saveElectronics, "saver-electronics");
        Thread clothingSaver = new Thread(saveClothing, "saver-clothing");
        electronicsSaver.start();
        clothingSaver.start();
        electronicsSaver.join(); // чекаємо, поки обидва потоки завершать запис
        clothingSaver.join();
        System.out.println("  У сховищі " + storage.size() + " замовлень: " + storage.countByProductType());

        // Посилання на статичний метод для кожного замовлення
        storage.findAll().forEach(OrderProcessor::processOrder);

        // ---------- 3. Фільтрація за типом: зі змішаного сховища отримуємо типізовані списки ----------
        List<Order<Electronics>> storedElectronics = storage.findByType(Electronics.class);
        List<Order<Clothing>> storedClothing = storage.findByType(Clothing.class);

        // ---------- 4. Паралельна обробка: пул потоків + посилання на метод екземпляра ----------
        section("3. Паралельна обробка (" + WORKER_THREADS + " потоки)");
        OrderProcessor<Electronics> electronicsProcessor = new OrderProcessor<>(Electronics.class);
        OrderProcessor<Clothing> clothingProcessor = new OrderProcessor<>(Clothing.class);

        List<ProcessingResult<? extends Product>> allResults = new ArrayList<>();
        try (OrderDispatcher dispatcher = new OrderDispatcher("worker", WORKER_THREADS)) {
            List<ProcessingResult<Electronics>> electronicsResults =
                    dispatcher.processAll(storedElectronics, electronicsProcessor::process);
            List<ProcessingResult<Clothing>> clothingResults =
                    dispatcher.processAll(storedClothing, clothingProcessor::process);

            allResults.addAll(electronicsResults);
            allResults.addAll(clothingResults);
            allResults.forEach(Main::printResult);

            System.out.println();
            System.out.println("  Статистика: " + dispatcher.getStatistics());
        }

        // ---------- 5. Виключення, специфічні для узагальнень ----------
        section("4. Обробка виключень узагальнених типів");
        Order<? extends Product> unknown = storedClothing.get(0); // тип товару «забули»
        try {
            electronicsProcessor.accept(unknown);
            System.out.println("  Замовлення прийняте");
        } catch (ProductTypeMismatchException e) {
            System.out.println("  ProductTypeMismatchException: " + e.getMessage());
        }

        // Обхід перевірки компілятора через raw type: обробник все одно не пропустить чужий товар
        @SuppressWarnings({"rawtypes", "unchecked"})
        OrderProcessor raw = electronicsProcessor;
        @SuppressWarnings("unchecked")
        ProcessingResult<?> rawResult = raw.process(storedClothing.get(1));
        System.out.println("  Raw type: " + rawResult.getMessage());

        // ---------- 6. Підсумки: Stream API, лямбди, посилання на методи ----------
        section("5. Підсумки");
        List<Order<? extends Product>> completed = storage.findBy(order -> order.getStatus() == OrderStatus.COMPLETED);
        System.out.println("  Виконано замовлень за категоріями:");
        Orders.countByCategory(completed).forEach((category, count) ->
                System.out.println("    " + category.getTitle() + ": " + count));
        System.out.printf("  Вартість без знижок: %.2f грн%n", Orders.totalPrice(completed));
        System.out.printf("  Виручка зі знижками: %.2f грн%n", allResults.stream()
                .filter(ProcessingResult::isSuccess)
                .mapToDouble(ProcessingResult::getFinalPrice)
                .sum());

        System.out.println("  Три найдорожчі замовлення:");
        allResults.stream()
                .filter(ProcessingResult::isSuccess)
                .sorted(Comparator.comparingDouble((ProcessingResult<? extends Product> r) -> r.getFinalPrice()).reversed())
                .limit(3)
                .forEach(r -> System.out.printf("    #%d %s — %.2f грн%n",
                        r.getOrder().getId(), r.getOrder().getProduct().getName(), r.getFinalPrice()));
    }

    private static void printResult(ProcessingResult<? extends Product> result) {
        Order<? extends Product> order = result.getOrder();
        if (result.isSuccess()) {
            System.out.printf("  [%s] #%-2d %-28s %d шт. -> %10.2f грн (%s)%n",
                    result.getThreadName(), order.getId(), order.getProduct().getName(),
                    order.getQuantity(), result.getFinalPrice(), result.getMessage());
        } else {
            System.out.printf("  [%s] #%-2d ПОМИЛКА: %s%n", result.getThreadName(), order.getId(), result.getMessage());
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
