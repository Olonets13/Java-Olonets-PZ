package ua.olonets.order.storage.internal;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ВНУТРІШНІЙ клас модуля order.storage (пакет не експортується).
 * Лічильник збережених замовлень за типом товару. Потокобезпечний:
 * ConcurrentHashMap.computeIfAbsent + AtomicInteger замість synchronized.
 */
public final class TypeIndex {

    private final Map<Class<?>, AtomicInteger> counters = new ConcurrentHashMap<>();

    public void register(Class<?> productType) {
        counters.computeIfAbsent(productType, type -> new AtomicInteger()).incrementAndGet();
    }

    public void unregister(Class<?> productType) {
        AtomicInteger counter = counters.get(productType);
        if (counter != null) {
            counter.decrementAndGet();
        }
    }

    // Знімок поточного стану, відсортований за назвою класу
    public Map<String, Integer> snapshot() {
        Map<String, Integer> result = new TreeMap<>();
        counters.forEach((type, counter) -> {
            if (counter.get() > 0) {
                result.put(type.getSimpleName(), counter.get());
            }
        });
        return result;
    }
}
