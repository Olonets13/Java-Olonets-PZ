package ua.olonets.order.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Замовлення на товар типу T. Обмеження &lt;T extends Product&gt; не дозволить
 * створити, наприклад, Order&lt;String&gt; — це помилка компіляції.
 *
 * Order&lt;Electronics&gt; і Order&lt;Clothing&gt; — різні типи для компілятора,
 * тому замовлення на одяг не можна випадково передати обробнику електроніки.
 *
 * Створення через Lombok @Builder (для узагальненого класу тип вказується явно або виводиться):
 *   Order.<Electronics>builder().id(1).product(laptop).quantity(2).customer("Іван").build();
 */
@Getter
@ToString
public class Order<T extends Product> {

    private final long id;
    private final T product;
    private final int quantity;
    private final String customer;
    private final LocalDateTime createdAt;

    // volatile: статус змінює потік-обробник, а читає головний потік
    @Setter
    private volatile OrderStatus status;

    @Builder
    public Order(long id, T product, int quantity, String customer) {
        this.id = id;
        this.product = Objects.requireNonNull(product, "Замовлення без товару неможливе");
        this.quantity = quantity;   // коректність кількості перевіряє обробник (InvalidOrderException)
        this.customer = customer;
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.NEW;
    }

    public double getTotalPrice() {
        return product.getPrice() * quantity;
    }

    public ProductCategory getCategory() {
        return product.getCategory();
    }
}
