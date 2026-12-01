package ua.olonets.order.concurrency;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ua.olonets.order.model.Electronics;
import ua.olonets.order.model.Order;
import ua.olonets.order.model.OrderStatus;
import ua.olonets.order.processing.OrderProcessor;
import ua.olonets.order.processing.ProcessingResult;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

class OrderDispatcherTest {

    private static List<Order<Electronics>> orders(int count, int quantity) {
        return LongStream.rangeClosed(1, count)
                .mapToObj(id -> Order.<Electronics>builder()
                        .id(id)
                        .product(Electronics.builder().id(id).name("Товар " + id).price(100).brand("Sony").warrantyMonths(12).build())
                        .quantity(quantity)
                        .customer("Покупець")
                        .build())
                .collect(Collectors.toList());
    }

    @Test
    void processesAllOrdersInSeveralThreadsAndKeepsOrder() {
        OrderProcessor<Electronics> processor = new OrderProcessor<>(Electronics.class, 30);
        List<Order<Electronics>> orders = orders(12, 1);

        List<ProcessingResult<Electronics>> results;
        ProcessingStatistics statistics;
        try (OrderDispatcher dispatcher = new OrderDispatcher("test", 4)) {
            results = dispatcher.processAll(orders, processor::process);
            statistics = dispatcher.getStatistics();
        }

        Assertions.assertEquals(12, results.size());
        for (int i = 0; i < orders.size(); i++) {
            Assertions.assertSame(orders.get(i), results.get(i).getOrder(), "Порядок результатів збігається з порядком замовлень");
        }
        Assertions.assertTrue(orders.stream().allMatch(o -> o.getStatus() == OrderStatus.COMPLETED));
        Assertions.assertEquals(12, statistics.getCompleted());
        Assertions.assertEquals(1_200.0, statistics.getRevenue(), 0.001);
        Assertions.assertTrue(statistics.getThreads().size() > 1, "Роботу мали виконувати кілька потоків: " + statistics.getThreads());
        Assertions.assertTrue(statistics.getThreads().stream().allMatch(name -> name.startsWith("test-")));
    }

    @Test
    void failedOrdersAreCountedNotLost() {
        OrderProcessor<Electronics> processor = new OrderProcessor<>(Electronics.class, 0);

        try (OrderDispatcher dispatcher = new OrderDispatcher("test", 2)) {
            List<ProcessingResult<Electronics>> results = dispatcher.processAll(orders(3, 0), processor::process);

            Assertions.assertTrue(results.stream().noneMatch(ProcessingResult::isSuccess));
            Assertions.assertEquals(3, dispatcher.getStatistics().getFailed());
        }
    }

    @Test
    void unexpectedExceptionInHandlerBecomesFailedResult() {
        try (OrderDispatcher dispatcher = new OrderDispatcher("test", 2)) {
            List<ProcessingResult<Electronics>> results = dispatcher.processAll(orders(2, 1), order -> {
                throw new IllegalStateException("збій");
            });

            Assertions.assertTrue(results.stream().noneMatch(ProcessingResult::isSuccess));
            Assertions.assertTrue(results.get(0).getMessage().contains("IllegalStateException: збій"), results.get(0).getMessage());
            Assertions.assertEquals(OrderStatus.FAILED, results.get(0).getOrder().getStatus());
        }
    }

    @Test
    void closeStopsThePool() {
        OrderDispatcher dispatcher = new OrderDispatcher("test", 1);
        dispatcher.close();

        Assertions.assertTrue(dispatcher.isClosed());
    }

    @Test
    void threadCountMustBePositive() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OrderDispatcher("test", 0));
    }
}
