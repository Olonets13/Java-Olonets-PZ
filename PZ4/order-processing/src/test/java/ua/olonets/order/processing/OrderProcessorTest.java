package ua.olonets.order.processing;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ua.olonets.order.model.Clothing;
import ua.olonets.order.model.ClothingSize;
import ua.olonets.order.model.Electronics;
import ua.olonets.order.model.Order;
import ua.olonets.order.model.OrderStatus;
import ua.olonets.order.model.Product;
import ua.olonets.order.model.ProductCategory;

import java.util.List;

class OrderProcessorTest {

    // Затримка 0 — тести не чекають на імітацію обробки
    private final OrderProcessor<Electronics> electronicsProcessor = new OrderProcessor<>(Electronics.class, 0);
    private final OrderProcessor<Clothing> clothingProcessor = new OrderProcessor<>(Clothing.class, 0);

    private static Electronics laptop() {
        return Electronics.builder().id(1).name("Ноутбук").price(30_000).brand("Lenovo").warrantyMonths(24).build();
    }

    private static Clothing hoodie() {
        return Clothing.builder().id(2).name("Худі").price(1_000).size(ClothingSize.M).material("бавовна").color("чорний").build();
    }

    private static <T extends Product> Order<T> order(long id, T product, int quantity) {
        return Order.<T>builder().id(id).product(product).quantity(quantity).customer("Тестовий покупець").build();
    }

    @Test
    void builderFillsParentAndChildFields() {
        Electronics laptop = laptop();

        Assertions.assertEquals("Ноутбук", laptop.getName());     // поле Product
        Assertions.assertEquals(30_000.0, laptop.getPrice());     // поле Product
        Assertions.assertEquals("Lenovo", laptop.getBrand());     // поле Electronics
        Assertions.assertEquals(ProductCategory.ELECTRONICS, laptop.getCategory());
        Assertions.assertEquals(ClothingSize.M, hoodie().getSize());
    }

    @Test
    void productValidatesPrice() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Electronics.builder().id(1).name("Телефон").price(-1).build());
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Clothing.builder().id(1).name(" ").price(100).build());
    }

    @Test
    void successfulProcessingWithoutDiscount() {
        Order<Electronics> order = order(1, laptop(), 2);

        ProcessingResult<Electronics> result = electronicsProcessor.process(order);

        Assertions.assertTrue(result.isSuccess());
        Assertions.assertEquals(60_000.0, result.getFinalPrice(), 0.001);
        Assertions.assertEquals(OrderStatus.COMPLETED, order.getStatus());
        Assertions.assertSame(order, result.getOrder());
    }

    @Test
    void bulkDiscountDependsOnProductType() {
        // 3 шт.: електроніка -5%, одяг -10%
        Assertions.assertEquals(85_500.0, electronicsProcessor.process(order(1, laptop(), 3)).getFinalPrice(), 0.001);
        Assertions.assertEquals(2_700.0, clothingProcessor.process(order(2, hoodie(), 3)).getFinalPrice(), 0.001);
    }

    @Test
    void invalidQuantityGivesFailedResult() {
        Order<Clothing> order = order(5, hoodie(), 0);

        ProcessingResult<Clothing> result = clothingProcessor.process(order);

        Assertions.assertTrue(!result.isSuccess());
        Assertions.assertEquals(OrderStatus.FAILED, order.getStatus());
        Assertions.assertTrue(result.getMessage().contains("кількість"), result.getMessage());
    }

    @Test
    void processOrThrowThrowsInvalidOrderException() {
        Assertions.assertThrows(InvalidOrderException.class,
                () -> clothingProcessor.processOrThrow(order(6, hoodie(), 101)));
        Assertions.assertThrows(InvalidOrderException.class,
                () -> clothingProcessor.processOrThrow(Order.<Clothing>builder().id(7).product(hoodie()).quantity(1).customer("").build()));
    }

    @Test
    void acceptChecksProductTypeAtRuntime() throws ProductTypeMismatchException {
        Order<? extends Product> electronicsOrder = order(1, laptop(), 1);
        Order<? extends Product> clothingOrder = order(2, hoodie(), 1);

        Order<Electronics> accepted = electronicsProcessor.accept(electronicsOrder);
        Assertions.assertSame(electronicsOrder, accepted);

        ProductTypeMismatchException e = Assertions.assertThrows(ProductTypeMismatchException.class,
                () -> electronicsProcessor.accept(clothingOrder));
        Assertions.assertEquals(Electronics.class, e.getExpectedType());
        Assertions.assertEquals(Clothing.class, e.getActualType());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void rawTypeCannotSneakForeignOrder() {
        Order<Clothing> clothingOrder = order(3, hoodie(), 1);
        OrderProcessor raw = electronicsProcessor; // обхід перевірок компілятора

        ProcessingResult<?> result = raw.process(clothingOrder);

        Assertions.assertTrue(!result.isSuccess());
        Assertions.assertTrue(result.getMessage().contains("Очікувався товар типу Electronics"), result.getMessage());
        Assertions.assertEquals(OrderStatus.NEW, clothingOrder.getStatus(), "Статус чужого замовлення не змінюється");
    }

    @Test
    void ordersFilterByTypeAndTotals() {
        List<Order<? extends Product>> mixed = List.of(order(1, laptop(), 1), order(2, hoodie(), 2), order(3, hoodie(), 1));

        List<Order<Clothing>> clothes = Orders.filterByType(mixed, Clothing.class);

        Assertions.assertEquals(2, clothes.size());
        Assertions.assertEquals(33_000.0, Orders.totalPrice(mixed), 0.001);
        Assertions.assertEquals(2L, Orders.countByCategory(mixed).get(ProductCategory.CLOTHING));
    }
}
