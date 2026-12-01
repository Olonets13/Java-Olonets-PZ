package ua.olonets.order.model;

import lombok.Getter;
import lombok.ToString;

/**
 * Базовий тип товару. Усі узагальнення системи обмежені ним: &lt;T extends Product&gt;,
 * тому обробляти можна лише Product та його підтипи (Electronics, Clothing, ...).
 *
 * Клас абстрактний: «просто товару» не буває, лише конкретні види.
 */
@Getter
@ToString
public abstract class Product {

    private final long id;
    private final String name;
    private final double price;

    protected Product(long id, String name, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Назва товару не може бути порожньою");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Ціна не може бути від'ємною: " + price);
        }
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // Кожен підтип сам повідомляє свою категорію
    public abstract ProductCategory getCategory();
}
