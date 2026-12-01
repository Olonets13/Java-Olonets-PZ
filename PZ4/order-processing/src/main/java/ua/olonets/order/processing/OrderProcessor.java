package ua.olonets.order.processing;

import ua.olonets.order.model.Order;
import ua.olonets.order.model.OrderStatus;
import ua.olonets.order.model.Product;
import ua.olonets.order.processing.internal.DiscountPolicy;
import ua.olonets.order.processing.internal.OrderValidator;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Обробник замовлень на товари типу T, де T обмежений Product: &lt;T extends Product&gt;.
 *
 *   OrderProcessor&lt;Electronics&gt; ok    = new OrderProcessor&lt;&gt;(Electronics.class);
 *   OrderProcessor&lt;String&gt;      error = ...;  // не скомпілюється: String не є Product
 *
 * Class&lt;T&gt; (type token) зберігається, бо через стирання типів T під час виконання невідомий,
 * а він потрібен для перевірки типу товару (ProductTypeMismatchException).
 *
 * Обробник не має змінюваного стану, тому один екземпляр безпечно використовувати з багатьох потоків.
 */
public class OrderProcessor<T extends Product> {

    private static final long DEFAULT_MAX_DELAY_MS = 150;

    private final Class<T> productType;
    private final DiscountPolicy discountPolicy; // внутрішній клас модуля, ззовні недоступний
    private final long maxDelayMillis;           // імітація тривалої обробки

    public OrderProcessor(Class<T> productType) {
        this(productType, DEFAULT_MAX_DELAY_MS);
    }

    public OrderProcessor(Class<T> productType, long maxDelayMillis) {
        this.productType = Objects.requireNonNull(productType, "Потрібно вказати тип товару");
        this.discountPolicy = DiscountPolicy.forType(productType);
        this.maxDelayMillis = Math.max(0, maxDelayMillis);
    }

    public Class<T> getProductType() {
        return productType;
    }

    /**
     * Обробляє замовлення і НІКОЛИ не кидає перевіряємих виключень: помилка перетворюється
     * на ProcessingResult з success = false. Саме цей метод зручно передавати в потоки
     * як посилання на метод: processor::process.
     */
    public ProcessingResult<T> process(Order<T> order) {
        try {
            return processOrThrow(order);
        } catch (ProductTypeMismatchException e) {
            // Чуже замовлення: його статус не змінюємо — його має обробити інший обробник
            return ProcessingResult.failure(order, e.getMessage());
        } catch (OrderProcessingException e) {
            order.setStatus(OrderStatus.FAILED);
            return ProcessingResult.failure(order, e.getMessage());
        }
    }

    /**
     * Те саме, але помилки передаються далі у вигляді виключень — для коду, який хоче обробити їх сам.
     */
    public ProcessingResult<T> processOrThrow(Order<T> order) throws OrderProcessingException {
        Objects.requireNonNull(order, "Замовлення не може бути null");

        // Захист від «забруднення купи» (heap pollution): через raw type сюди могло потрапити
        // замовлення з товаром іншого типу. Компілятор цього вже не бачить — перевіряємо самі,
        // і робимо це ДО зміни статусу, щоб не зіпсувати чуже замовлення.
        checkProductType(order.getProduct());

        order.setStatus(OrderStatus.PROCESSING);
        OrderValidator.validate(order);
        simulateWork();

        double finalPrice = discountPolicy.apply(order);
        order.setStatus(OrderStatus.COMPLETED);
        String message = finalPrice < order.getTotalPrice()
                ? String.format("знижка %.0f%%", (1 - finalPrice / order.getTotalPrice()) * 100)
                : "без знижки";
        return ProcessingResult.success(order, finalPrice, message);
    }

    /**
     * Безпечне приведення замовлення невідомого типу Order&lt;? extends Product&gt; до Order&lt;T&gt;.
     * Якщо товар не того типу — ProductTypeMismatchException замість ClassCastException
     * десь пізніше в непередбачуваному місці.
     */
    @SuppressWarnings("unchecked") // безпечно: тип товару перевірено через productType.isInstance
    public Order<T> accept(Order<? extends Product> order) throws ProductTypeMismatchException {
        checkProductType(order.getProduct());
        return (Order<T>) order;
    }

    /**
     * Проста статична «обробка» для демонстрації посилання на метод:
     *   orders.forEach(OrderProcessor::processOrder);
     * Приймає замовлення на будь-який товар — wildcard з обмеженням &lt;? extends Product&gt;.
     */
    public static void processOrder(Order<? extends Product> order) {
        Product product = order.getProduct();
        System.out.printf("  Отримано замовлення #%d: %s (%s), %d шт. — потік %s%n",
                order.getId(), product.getName(), product.getCategory().getTitle(),
                order.getQuantity(), Thread.currentThread().getName());
    }

    // ---------- Допоміжні методи ----------

    private void checkProductType(Product product) throws ProductTypeMismatchException {
        if (!productType.isInstance(product)) {
            throw new ProductTypeMismatchException(productType, product.getClass());
        }
    }

    private void simulateWork() throws OrderProcessingException {
        if (maxDelayMillis == 0) {
            return;
        }
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(maxDelayMillis / 3, maxDelayMillis + 1));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // відновлюємо прапорець переривання
            throw new OrderProcessingException("Обробку перервано", e);
        }
    }
}
