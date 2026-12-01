package ua.olonets.order.app;

import com.github.javafaker.Faker;
import ua.olonets.order.model.Clothing;
import ua.olonets.order.model.ClothingSize;
import ua.olonets.order.model.Electronics;
import ua.olonets.order.model.Order;
import ua.olonets.order.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Наповнення об'єктів випадковими даними через JavaFaker
 * і створення товарів через Builder (Lombok @Builder).
 */
public class OrderGenerator {

    private static final String[] GADGETS = {"Ноутбук", "Смартфон", "Планшет", "Навушники", "Монітор", "Смарт-годинник", "Колонка"};
    private static final String[] BRANDS = {"Samsung", "Apple", "Lenovo", "Xiaomi", "Sony", "Asus", "LG"};
    private static final String[] GARMENTS = {"Футболка", "Худі", "Куртка", "Джинси", "Светр", "Сукня", "Сорочка"};
    private static final String[] MATERIALS = {"бавовна", "льон", "вовна", "поліестер", "денім", "кашемір"};
    private static final String[] COLORS = {"чорний", "білий", "сірий", "синій", "зелений", "бежевий", "червоний"};

    private final Faker faker;
    // AtomicLong — щоб id були унікальними, навіть якщо генератор викличуть з різних потоків
    private final AtomicLong productIds = new AtomicLong(1);
    private final AtomicLong orderIds = new AtomicLong(1);

    public OrderGenerator(long seed) {
        // Українська локаль: імена покупців і міста — українською
        this.faker = new Faker(Locale.forLanguageTag("uk"), new Random(seed));
    }

    public Electronics randomElectronics() {
        return Electronics.builder()
                .id(productIds.getAndIncrement())
                .name(faker.options().option(GADGETS) + " " + faker.bothify("??-###").toUpperCase(Locale.ROOT))
                .brand(faker.options().option(BRANDS))
                .price(faker.number().randomDouble(2, 1_500, 60_000))
                .warrantyMonths(faker.options().option(6, 12, 24, 36))
                .build();
    }

    public Clothing randomClothing() {
        return Clothing.builder()
                .id(productIds.getAndIncrement())
                .name(faker.options().option(GARMENTS))
                .price(faker.number().randomDouble(2, 300, 6_000))
                .size(faker.options().option(ClothingSize.values()))
                .material(faker.options().option(MATERIALS))
                .color(faker.options().option(COLORS))
                .build();
    }

    // Замовлення на конкретний товар; тип T виводиться з аргументу
    public <T extends Product> Order<T> orderFor(T product) {
        return Order.<T>builder()
                .id(orderIds.getAndIncrement())
                .product(product)
                .quantity(faker.number().numberBetween(1, 5)) // 1..4
                .customer(faker.name().fullName() + ", " + faker.address().city())
                .build();
    }

    // Замовлення з навмисно некоректною кількістю — для демонстрації обробки помилок
    public <T extends Product> Order<T> invalidOrderFor(T product) {
        return Order.<T>builder()
                .id(orderIds.getAndIncrement())
                .product(product)
                .quantity(0)
                .customer(faker.name().fullName())
                .build();
    }

    /**
     * count замовлень; звідки брати товар, передається як Supplier — зазвичай посиланням на метод:
     *   generator.orders(5, generator::randomElectronics)
     */
    public <T extends Product> List<Order<T>> orders(int count, Supplier<T> productFactory) {
        return Stream.generate(productFactory)
                .limit(count)
                .map(this::orderFor)
                .collect(Collectors.toCollection(ArrayList::new)); // змінюваний список: до нього можна додавати
    }
}
