package shop;

import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Кошик: зберігає товари, які користувач додав.
 *
 * @NoArgsConstructor замінює ручний конструктор Cart() з презентації;
 * список ініціалізується прямо в оголошенні поля.
 *
 * Гетер getProducts() НЕ генеруємо через @Getter навмисно:
 * Lombok повернув би сам внутрішній список, і його можна було б змінити ззовні.
 * Тому, як і в презентації, повертаємо копію.
 */
@NoArgsConstructor
public class Cart {

    private final List<Product> products = new ArrayList<>(); // Список товарів у кошику

    // Додавання товару до кошика
    public void addProduct(Product product) {
        products.add(product);
    }

    // Видалення товару з кошика (видаляється одна одиниця)
    public boolean removeProduct(Product product) {
        return products.remove(product);
    }

    // Видалення товару з кошика за ID (самостійна робота)
    public boolean removeProductById(int id) {
        for (Product product : products) {
            if (product.getId() == id) {
                return products.remove(product);
            }
        }
        return false;
    }

    // Копія списку, щоб запобігти змінам ззовні
    public List<Product> getProducts() {
        return new ArrayList<>(products);
    }

    public boolean isEmpty() {
        return products.isEmpty();
    }

    // Очищення кошика після оформлення замовлення
    public void clear() {
        products.clear();
    }

    // Загальна вартість товарів у кошику
    public double getTotalPrice() {
        double total = 0;
        for (Product product : products) {
            total += product.getPrice();
        }
        return total;
    }

    @Override
    public String toString() {
        if (products.isEmpty()) {
            return "Кошик порожній.";
        }
        StringBuilder sb = new StringBuilder("Кошик містить:\n");
        for (Product product : products) {
            sb.append(product).append("\n");
        }
        sb.append(String.format("Загальна вартість: %.2f", getTotalPrice()));
        return sb.toString();
    }
}
