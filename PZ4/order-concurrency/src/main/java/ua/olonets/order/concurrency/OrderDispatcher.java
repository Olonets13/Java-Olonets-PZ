package ua.olonets.order.concurrency;

import ua.olonets.order.concurrency.internal.NamedThreadFactory;
import ua.olonets.order.model.Order;
import ua.olonets.order.model.OrderStatus;
import ua.olonets.order.model.Product;
import ua.olonets.order.processing.ProcessingResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Розподіляє замовлення між потоками пулу.
 *
 * Що саме робити із замовленням, передається ззовні функцією — найчастіше посиланням на метод:
 *   dispatcher.processAll(orders, processor::process);
 *
 * Реалізує AutoCloseable, тому використовується в try-with-resources: пул гарантовано зупиниться.
 */
public class OrderDispatcher implements AutoCloseable {

    private static final long SHUTDOWN_TIMEOUT_SECONDS = 10;

    private final ExecutorService executor;
    private final ProcessingStatistics statistics = new ProcessingStatistics();

    public OrderDispatcher(String threadNamePrefix, int threadCount) {
        if (threadCount < 1) {
            throw new IllegalArgumentException("Кількість потоків має бути додатною: " + threadCount);
        }
        this.executor = Executors.newFixedThreadPool(threadCount, new NamedThreadFactory(threadNamePrefix));
    }

    /**
     * Асинхронно обробляє одне замовлення. Завдання для пулу — лямбда-вираз.
     * Якщо обробник кинув непередбачене виключення, результат не губиться:
     * exceptionally() перетворює його на ProcessingResult з помилкою.
     */
    public <T extends Product> CompletableFuture<ProcessingResult<T>> submit(
            Order<T> order, Function<? super Order<T>, ProcessingResult<T>> handler) {

        return CompletableFuture
                .supplyAsync(() -> handler.apply(order), executor)
                .exceptionally(error -> {
                    order.setStatus(OrderStatus.FAILED);
                    return ProcessingResult.failure(order, "Неочікувана помилка: " + unwrap(error));
                })
                .whenComplete((result, error) -> statistics.record(result));
    }

    /**
     * Обробляє весь список паралельно і повертає результати в тому самому порядку, що й замовлення.
     */
    public <T extends Product> List<ProcessingResult<T>> processAll(
            List<Order<T>> orders, Function<? super Order<T>, ProcessingResult<T>> handler) {

        List<CompletableFuture<ProcessingResult<T>>> futures = orders.stream()
                .map(order -> submit(order, handler))        // спочатку запускаємо ВСІ завдання
                .collect(Collectors.toList());

        return futures.stream()
                .map(CompletableFuture::join)                // потім чекаємо на кожне
                .collect(Collectors.toList());
    }

    public ProcessingStatistics getStatistics() {
        return statistics;
    }

    @Override
    public void close() {
        executor.shutdown(); // нові завдання не приймаються, поточні доробляються
        try {
            if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public boolean isClosed() {
        return executor.isShutdown();
    }

    private static String unwrap(Throwable error) {
        Throwable cause = (error instanceof CompletionException && error.getCause() != null) ? error.getCause() : error;
        return cause.getClass().getSimpleName() + (cause.getMessage() != null ? ": " + cause.getMessage() : "");
    }
}
