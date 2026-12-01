package ua.olonets.order.storage;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ua.olonets.order.model.Clothing;
import ua.olonets.order.model.ClothingSize;
import ua.olonets.order.model.Electronics;
import ua.olonets.order.model.Order;
import ua.olonets.order.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class OrderStorageTest {

    private static Order<Electronics> electronicsOrder(long id) {
        Electronics phone = Electronics.builder().id(id).name("Смартфон").price(10_000).brand("Xiaomi").warrantyMonths(12).build();
        return Order.<Electronics>builder().id(id).product(phone).quantity(1).customer("Покупець").build();
    }

    private static Order<Clothing> clothingOrder(long id) {
        Clothing shirt = Clothing.builder().id(id).name("Сорочка").price(800).size(ClothingSize.L).material("льон").color("білий").build();
        return Order.<Clothing>builder().id(id).product(shirt).quantity(2).customer("Покупець").build();
    }

    @Test
    void saveAndFind() {
        OrderStorage<Product> storage = new OrderStorage<>();
        storage.save(electronicsOrder(1));
        storage.save(clothingOrder(2));

        Assertions.assertEquals(2, storage.size());
        Assertions.assertTrue(storage.findById(2).isPresent());
        Assertions.assertTrue(storage.findById(99).isEmpty());
        Assertions.assertEquals(List.of(1L, 2L), storage.findAll().stream().map(Order::getId).toList());
    }

    @Test
    void duplicateIdIsRejected() {
        OrderStorage<Product> storage = new OrderStorage<>();
        storage.save(electronicsOrder(1));

        Assertions.assertThrows(IllegalStateException.class, () -> storage.save(clothingOrder(1)));
        Assertions.assertEquals(1, storage.size());
    }

    @Test
    void findByTypeReturnsTypedOrders() {
        OrderStorage<Product> storage = new OrderStorage<>();
        storage.save(clothingOrder(3));
        storage.save(electronicsOrder(1));
        storage.save(clothingOrder(2));

        List<Order<Clothing>> clothes = storage.findByType(Clothing.class);

        Assertions.assertEquals(List.of(2L, 3L), clothes.stream().map(Order::getId).toList());
        // Тип уже відомий компілятору — приведення не потрібне
        Assertions.assertEquals("льон", clothes.get(0).getProduct().getMaterial());
        Assertions.assertEquals(Map.of("Clothing", 2, "Electronics", 1), storage.countByProductType());
    }

    @Test
    void findByConditionAndRemove() {
        OrderStorage<Product> storage = new OrderStorage<>();
        storage.save(electronicsOrder(1));
        storage.save(clothingOrder(2));

        Assertions.assertEquals(1, storage.findBy(order -> order.getTotalPrice() > 5_000).size());
        Assertions.assertTrue(storage.remove(1));
        Assertions.assertTrue(!storage.remove(1));
        Assertions.assertEquals(Map.of("Clothing", 1), storage.countByProductType());
    }

    @Test
    void concurrentSavesAreNotLost() throws InterruptedException {
        OrderStorage<Product> storage = new OrderStorage<>();
        int threads = 8;
        int perThread = 500;
        List<Thread> workers = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            long start = (long) t * perThread;
            boolean electronics = t % 2 == 0;
            // Кожен потік — лямбда-вираз, що зберігає свою порцію замовлень
            Thread worker = new Thread(() -> {
                for (long id = start; id < start + perThread; id++) {
                    storage.save(electronics ? electronicsOrder(id) : clothingOrder(id));
                }
            });
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }

        Assertions.assertEquals(threads * perThread, storage.size());
        Assertions.assertEquals(Map.of("Clothing", 2_000, "Electronics", 2_000), storage.countByProductType());
    }
}
