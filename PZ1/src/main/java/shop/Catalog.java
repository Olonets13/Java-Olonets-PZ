package shop;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Каталог товарів магазину: зберігає товари та категорії і вміє шукати серед них.
 * Замість ланцюжка if (id == 1) ... else if (id == 2) ... з презентації
 * товар шукається за ID у списку, тому каталог можна розширювати без зміни меню.
 */
@Getter
public class Catalog {

    private final List<Category> categories = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();

    public void addCategory(Category category) {
        categories.add(category);
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public Optional<Product> findById(int id) {
        for (Product product : products) {
            if (product.getId() == id) {
                return Optional.of(product);
            }
        }
        return Optional.empty();
    }

    // Пошук за частиною назви, без урахування регістру (самостійна робота)
    public List<Product> searchByName(String query) {
        String q = query.trim().toLowerCase();
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (product.getName().toLowerCase().contains(q)) {
                result.add(product);
            }
        }
        return result;
    }

    // Пошук за назвою категорії (самостійна робота)
    public List<Product> searchByCategory(String categoryName) {
        String q = categoryName.trim().toLowerCase();
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            Category category = product.getCategory();
            if (category != null && category.getName().toLowerCase().contains(q)) {
                result.add(product);
            }
        }
        return result;
    }
}
