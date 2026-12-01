package shop;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Замовлення, зібране з товарів у кошику.
 *
 * @Getter на класі   -> getId(), getProducts(), getTotalPrice(), getStatus(), getCreatedAt()
 * @Setter на полі    -> тільки setStatus(): решту полів після створення змінювати не можна.
 *
 * Конструктор Order(Cart) залишається ручним, бо він не просто присвоює поля,
 * а копіює товари з кошика і рахує суму — Lombok такого не генерує.
 */
@Getter
public class Order {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static int nextId = 1;

    private final int id;                    // Номер замовлення
    private final List<Product> products;    // Список товарів у замовленні
    private final double totalPrice;         // Загальна вартість
    private final LocalDateTime createdAt;   // Дата створення
    @Setter
    private OrderStatus status;              // Статус замовлення

    public Order(Cart cart) {
        this.id = nextId++;
        this.products = new ArrayList<>(cart.getProducts()); // Копіювання товарів з кошика
        this.totalPrice = cart.getTotalPrice();
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.NEW;                       // Стандартний статус
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Замовлення №" + id + " від " + createdAt.format(FORMAT) + ":\n");
        for (Product product : products) {
            sb.append(product).append("\n");
        }
        sb.append(String.format("Загальна вартість: %.2f%n", totalPrice));
        sb.append("Статус: ").append(status.getTitle());
        return sb.toString();
    }
}
