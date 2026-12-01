package ua.olonets.order.processing.internal;

import ua.olonets.order.model.Order;
import ua.olonets.order.model.Product;
import ua.olonets.order.processing.InvalidOrderException;

import java.util.List;
import java.util.function.Predicate;

/**
 * ВНУТРІШНІЙ клас модуля (пакет не експортується): правила перевірки замовлення.
 * Кожне правило — пара «умова (лямбда) + повідомлення».
 */
public final class OrderValidator {

    public static final int MAX_QUANTITY = 100;

    private static final List<Rule> RULES = List.of(
            new Rule(order -> order.getQuantity() > 0,
                    "кількість має бути більшою за нуль"),
            new Rule(order -> order.getQuantity() <= MAX_QUANTITY,
                    "кількість не може перевищувати " + MAX_QUANTITY),
            new Rule(order -> order.getCustomer() != null && !order.getCustomer().isBlank(),
                    "не вказано покупця"),
            new Rule(order -> order.getProduct().getPrice() > 0,
                    "товар без ціни не можна продати")
    );

    private OrderValidator() {
    }

    public static void validate(Order<? extends Product> order) throws InvalidOrderException {
        for (Rule rule : RULES) {
            if (!rule.condition.test(order)) {
                throw new InvalidOrderException("Замовлення #" + order.getId() + ": " + rule.message);
            }
        }
    }

    private static final class Rule {
        private final Predicate<Order<? extends Product>> condition;
        private final String message;

        private Rule(Predicate<Order<? extends Product>> condition, String message) {
            this.condition = condition;
            this.message = message;
        }
    }
}
