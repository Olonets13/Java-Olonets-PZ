package ua.olonets.order.processing;

import lombok.experimental.StandardException;

/**
 * Базове перевіряєме виключення обробки замовлень.
 * Lombok @StandardException генерує чотири стандартні конструктори.
 */
@StandardException
public class OrderProcessingException extends Exception {
    private static final long serialVersionUID = 1L;
}
