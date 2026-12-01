package shop;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Головний клас: консольне меню інтернет-магазину.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Catalog catalog = createCatalog();
        Cart cart = new Cart();
        List<Order> orderHistory = new ArrayList<>(); // Історія замовлень (самостійна робота)

        while (true) {
            printMenu();
            int choice = readInt("Ваш вибір: ");

            switch (choice) {
                case 1:
                    printProducts(catalog.getProducts());
                    break;
                case 2: {
                    int id = readInt("Введіть ID товару для додавання до кошика: ");
                    Optional<Product> product = catalog.findById(id);
                    if (product.isPresent()) {
                        cart.addProduct(product.get());
                        System.out.println("Додано: " + product.get().getName());
                    } else {
                        System.out.println("Товар з таким ID не знайдено.");
                    }
                    break;
                }
                case 3:
                    System.out.println(cart);
                    break;
                case 4: {
                    if (cart.isEmpty()) {
                        System.out.println("Кошик порожній, видаляти нічого.");
                        break;
                    }
                    System.out.println(cart);
                    int id = readInt("Введіть ID товару для видалення з кошика: ");
                    if (cart.removeProductById(id)) {
                        System.out.println("Товар видалено з кошика.");
                    } else {
                        System.out.println("Такого товару в кошику немає.");
                    }
                    break;
                }
                case 5:
                    if (cart.isEmpty()) {
                        System.out.println("Кошик порожній. Додайте товари перед оформленням замовлення.");
                    } else {
                        Order order = new Order(cart);
                        orderHistory.add(order);
                        System.out.println("Замовлення оформлено:");
                        System.out.println(order);
                        cart.clear();
                    }
                    break;
                case 6:
                    if (orderHistory.isEmpty()) {
                        System.out.println("Історія замовлень порожня.");
                    } else {
                        System.out.println("Історія замовлень:");
                        for (Order order : orderHistory) {
                            System.out.println(order);
                            System.out.println("----------------------------------------");
                        }
                    }
                    break;
                case 7: {
                    System.out.print("Введіть назву (або її частину): ");
                    String query = scanner.nextLine();
                    printProducts(catalog.searchByName(query));
                    break;
                }
                case 8: {
                    System.out.println("Доступні категорії:");
                    for (Category category : catalog.getCategories()) {
                        System.out.println("  " + category.getName());
                    }
                    System.out.print("Введіть назву категорії: ");
                    String query = scanner.nextLine();
                    printProducts(catalog.searchByCategory(query));
                    break;
                }
                case 0:
                    System.out.println("Дякуємо, що використовували наш магазин!");
                    return;
                default:
                    System.out.println("Невідома опція. Спробуйте ще раз.");
                    break;
            }
        }
    }

    // Створення категорій і товарів
    private static Catalog createCatalog() {
        Category electronics = new Category(1, "Електроніка");
        Category smartphones = new Category(2, "Смартфони");
        Category accessories = new Category(3, "Аксесуари");

        Catalog catalog = new Catalog();
        catalog.addCategory(electronics);
        catalog.addCategory(smartphones);
        catalog.addCategory(accessories);

        catalog.addProduct(new Product(1, "Ноутбук", 19999.99,
                "Високопродуктивний ноутбук для роботи та ігор", electronics));
        catalog.addProduct(new Product(2, "Смартфон", 12999.50,
                "Смартфон з великим екраном та високою автономністю", smartphones));
        catalog.addProduct(new Product(3, "Навушники", 2499.00,
                "Бездротові навушники з шумозаглушенням", accessories));
        catalog.addProduct(new Product(4, "Чохол для смартфона", 399.00,
                "Силіконовий чохол", accessories));
        catalog.addProduct(new Product(5, "Монітор", 7499.00,
                "27-дюймовий IPS монітор", electronics));
        return catalog;
    }

    private static void printMenu() {
        System.out.println("\nВиберіть опцію:");
        System.out.println("1 - Переглянути список товарів");
        System.out.println("2 - Додати товар до кошика");
        System.out.println("3 - Переглянути кошик");
        System.out.println("4 - Видалити товар з кошика");
        System.out.println("5 - Зробити замовлення");
        System.out.println("6 - Історія замовлень");
        System.out.println("7 - Пошук товару за назвою");
        System.out.println("8 - Пошук товарів за категорією");
        System.out.println("0 - Вийти");
    }

    private static void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("Товарів не знайдено.");
            return;
        }
        for (Product product : products) {
            System.out.println(product);
        }
    }

    // Читає ціле число; при некоректному вводі просить повторити замість падіння програми
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0; // кінець вводу — вихід
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Потрібно ввести число.");
            }
        }
    }
}
