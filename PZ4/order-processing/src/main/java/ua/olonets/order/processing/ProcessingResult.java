package ua.olonets.order.processing;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import ua.olonets.order.model.Order;
import ua.olonets.order.model.Product;

/**
 * Результат обробки одного замовлення: успіх чи помилка, підсумкова ціна, потік-обробник.
 * Узагальнений тим самим T, що й замовлення, тож Order&lt;Electronics&gt; дає ProcessingResult&lt;Electronics&gt;.
 */
@Getter
@ToString
public final class ProcessingResult<T extends Product> {

    private final Order<T> order;
    private final boolean success;
    private final double finalPrice;
    private final String message;
    private final String threadName;

    @Builder
    private ProcessingResult(Order<T> order, boolean success, double finalPrice, String message, String threadName) {
        this.order = order;
        this.success = success;
        this.finalPrice = finalPrice;
        this.message = message;
        this.threadName = threadName;
    }

    public static <T extends Product> ProcessingResult<T> success(Order<T> order, double finalPrice, String message) {
        return ProcessingResult.<T>builder()
                .order(order)
                .success(true)
                .finalPrice(finalPrice)
                .message(message)
                .threadName(Thread.currentThread().getName())
                .build();
    }

    public static <T extends Product> ProcessingResult<T> failure(Order<T> order, String message) {
        return ProcessingResult.<T>builder()
                .order(order)
                .success(false)
                .finalPrice(0)
                .message(message)
                .threadName(Thread.currentThread().getName())
                .build();
    }
}
