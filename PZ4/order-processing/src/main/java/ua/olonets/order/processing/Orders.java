package ua.olonets.order.processing;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ua.olonets.order.model.Order;
import ua.olonets.order.model.Product;
import ua.olonets.order.model.ProductCategory;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Узагальнені статичні методи для роботи зі списками замовлень.
 * Як у ПЗ2/ПЗ3: стану немає, тому abstract + приватний конструктор.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class Orders {

    /**
     * Вибирає з колекції змішаних замовлень лише ті, де товар має тип S.
     * Фільтрація — лямбда-вираз, перевірка типу — посилання на метод type::isInstance.
     *
     * @param <S> тип товару, обмежений Product
     */
    @SuppressWarnings("unchecked") // безпечно: залишаються лише замовлення з товаром типу S
    public static <S extends Product> List<Order<S>> filterByType(Collection<? extends Order<? extends Product>> orders,
                                                                    Class<S> type) {
        return orders.stream()
                .filter(order -> type.isInstance(order.getProduct()))
                .map(order -> (Order<S>) order)
                .collect(Collectors.toList());
    }

    /**
     * Загальна вартість. Wildcard &lt;? extends Product&gt; дозволяє передати і List&lt;Order&lt;Electronics&gt;&gt;,
     * і List&lt;Order&lt;Clothing&gt;&gt;, і змішаний список.
     */
    public static double totalPrice(Collection<? extends Order<? extends Product>> orders) {
        return orders.stream()
                .mapToDouble(Order::getTotalPrice)
                .sum();
    }

    // Кількість замовлень по категоріях
    public static Map<ProductCategory, Long> countByCategory(Collection<? extends Order<? extends Product>> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::getCategory,
                        () -> new EnumMap<>(ProductCategory.class),
                        Collectors.counting()));
    }
}
