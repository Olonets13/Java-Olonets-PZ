package ua.olonets.order.concurrency;

import ua.olonets.order.processing.ProcessingResult;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/**
 * Статистика обробки, яку одночасно оновлюють кілька потоків.
 *
 * Без синхронізації два потоки могли б одночасно прочитати completed = 5, обидва додати 1
 * і обидва записати 6 — одне замовлення «загубилося б» (race condition).
 * Тому всі методи synchronized: у кожен момент з об'єктом працює лише один потік.
 */
public class ProcessingStatistics {

    private int completed;
    private int failed;
    private double revenue;
    private final Set<String> threads = new TreeSet<>();

    // Конструктор доступний лише в цьому пакеті: статистику створює OrderDispatcher, ззовні її лише читають
    ProcessingStatistics() {
    }

    public synchronized void record(ProcessingResult<?> result) {
        if (result == null) {
            return;
        }
        if (result.isSuccess()) {
            completed++;
            revenue += result.getFinalPrice();
        } else {
            failed++;
        }
        threads.add(result.getThreadName());
    }

    public synchronized int getCompleted() {
        return completed;
    }

    public synchronized int getFailed() {
        return failed;
    }

    public synchronized int getTotal() {
        return completed + failed;
    }

    public synchronized double getRevenue() {
        return revenue;
    }

    // Копія, щоб зовнішній код не змінював набір в обхід synchronized
    public synchronized Set<String> getThreads() {
        return Collections.unmodifiableSet(new TreeSet<>(threads));
    }

    @Override
    public synchronized String toString() {
        return String.format("оброблено %d (успішно %d, з помилкою %d), виручка %.2f грн, потоки %s",
                getTotal(), completed, failed, revenue, threads);
    }
}
