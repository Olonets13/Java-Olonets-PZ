package ua.olonets.order.processing.internal;

import ua.olonets.order.model.Clothing;
import ua.olonets.order.model.Electronics;
import ua.olonets.order.model.Order;
import ua.olonets.order.model.Product;

import java.util.function.ToDoubleFunction;

/**
 * ВНУТРІШНІЙ клас модуля order.processing.
 *
 * Клас public, щоб його бачив OrderProcessor з іншого пакета цього ж модуля.
 * Але пакет internal не експортується в module-info.java, тому з order.storage,
 * order.concurrency чи order.app цей клас не можна навіть імпортувати — помилка компіляції.
 * Так правила знижок залишаються деталлю реалізації, яку можна змінювати без наслідків для інших модулів.
 */
public final class DiscountPolicy {

    public static final int BULK_QUANTITY = 3;

    private final ToDoubleFunction<Order<? extends Product>> rule; // правило знижки — лямбда

    private DiscountPolicy(ToDoubleFunction<Order<? extends Product>> rule) {
        this.rule = rule;
    }

    /**
     * Правила:
     *   електроніка — 5% від 3 штук;
     *   одяг        — 10% від 3 штук;
     *   інші товари — без знижки.
     */
    public static DiscountPolicy forType(Class<? extends Product> type) {
        if (Electronics.class.isAssignableFrom(type)) {
            return new DiscountPolicy(order -> bulk(order, 0.05));
        }
        if (Clothing.class.isAssignableFrom(type)) {
            return new DiscountPolicy(order -> bulk(order, 0.10));
        }
        return new DiscountPolicy(Order::getTotalPrice); // посилання на метод: без знижки
    }

    public double apply(Order<? extends Product> order) {
        return Math.round(rule.applyAsDouble(order) * 100) / 100.0; // округлення до копійок
    }

    private static double bulk(Order<? extends Product> order, double rate) {
        double total = order.getTotalPrice();
        return order.getQuantity() >= BULK_QUANTITY ? total * (1 - rate) : total;
    }
}
