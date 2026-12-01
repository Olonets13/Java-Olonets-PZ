package ua.olonets.order.storage;

import ua.olonets.order.model.Order;
import ua.olonets.order.model.Product;
import ua.olonets.order.processing.Orders;
import ua.olonets.order.storage.internal.TypeIndex;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Потокобезпечне сховище замовлень на товари типу T (T обмежений Product).
 *
 *   OrderStorage&lt;Product&gt;     — змішане сховище: і електроніка, і одяг;
 *   OrderStorage&lt;Electronics&gt; — лише електроніка, одяг не скомпілюється.
 *
 * save() приймає Order&lt;? extends T&gt;, тому в OrderStorage&lt;Product&gt; можна покласти
 * і Order&lt;Electronics&gt;, і Order&lt;Clothing&gt;.
 *
 * ConcurrentHashMap дозволяє зберігати замовлення одночасно з кількох потоків без synchronized.
 */
public class OrderStorage<T extends Product> {

    private final Map<Long, Order<? extends T>> orders = new ConcurrentHashMap<>();
    private final TypeIndex typeIndex = new TypeIndex(); // внутрішній клас модуля

    public OrderStorage() {
        // порожнє сховище
    }

    /**
     * @throws IllegalStateException якщо замовлення з таким id вже є
     */
    public void save(Order<? extends T> order) {
        Objects.requireNonNull(order, "Замовлення не може бути null");
        // putIfAbsent атомарний: два потоки не зможуть одночасно записати однаковий id
        Order<? extends T> previous = orders.putIfAbsent(order.getId(), order);
        if (previous != null) {
            throw new IllegalStateException("Замовлення #" + order.getId() + " вже збережене");
        }
        typeIndex.register(order.getProduct().getClass());
    }

    public Optional<Order<? extends T>> findById(long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public boolean remove(long id) {
        Order<? extends T> removed = orders.remove(id);
        if (removed != null) {
            typeIndex.unregister(removed.getProduct().getClass());
            return true;
        }
        return false;
    }

    // Усі замовлення, впорядковані за id
    public List<Order<? extends T>> findAll() {
        return findBy(order -> true);
    }

    // Пошук за довільною умовою, яку передають лямбда-виразом
    public List<Order<? extends T>> findBy(Predicate<? super Order<? extends T>> condition) {
        return orders.values().stream()
                .filter(condition)
                .sorted(Comparator.comparingLong(Order::getId))
                .collect(Collectors.toList());
    }

    /**
     * Замовлення лише на товари типу S. Обмеження &lt;S extends T&gt; гарантує,
     * що з OrderStorage&lt;Electronics&gt; не можна попросити одяг.
     *
     *   List&lt;Order&lt;Clothing&gt;&gt; clothes = storage.findByType(Clothing.class);
     */
    public <S extends T> List<Order<S>> findByType(Class<S> type) {
        List<Order<S>> result = Orders.filterByType(orders.values(), type);
        result.sort(Comparator.comparingLong(Order::getId));
        return result;
    }

    // Кількість збережених замовлень за класом товару: {Clothing=6, Electronics=6}
    public Map<String, Integer> countByProductType() {
        return typeIndex.snapshot();
    }

    public int size() {
        return orders.size();
    }
}
