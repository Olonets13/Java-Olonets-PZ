package ua.olonets.order.processing;

import lombok.experimental.StandardException;

/**
 * Замовлення не пройшло перевірку: кількість поза межами, немає покупця тощо.
 */
@StandardException
public class InvalidOrderException extends OrderProcessingException {
    private static final long serialVersionUID = 1L;
}
