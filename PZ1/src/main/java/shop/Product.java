package shop;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Товар інтернет-магазину.
 *
 * Lombok генерує:
 *   @Getter / @Setter    -> гетери та сетери для всіх полів (id, name, price, description, category)
 *   @AllArgsConstructor  -> Product(int id, String name, double price, String description, Category category)
 *   @NoArgsConstructor   -> Product()
 *   @EqualsAndHashCode   -> два товари рівні, якщо в них однаковий id
 *                           (потрібно, щоб коректно працювало видалення з кошика)
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Product {

    @EqualsAndHashCode.Include
    private int id;              // Унікальний ідентифікатор товару
    private String name;         // Назва товару
    private double price;        // Ціна товару
    private String description;  // Опис товару
    private Category category;   // Категорія товару

    // Метод для виведення інформації про товар
    @Override
    public String toString() {
        return "Товар{" +
                "id=" + id +
                ", назва='" + name + '\'' +
                ", ціна=" + price +
                ", опис='" + description + '\'' +
                ", категорія='" + (category != null ? category.getName() : "—") + '\'' +
                '}';
    }
}
