package ua.olonets.order.processing;

import lombok.Getter;

/**
 * Виключення, специфічне для узагальнень.
 *
 * Через стирання типів (type erasure) під час виконання Order&lt;Electronics&gt; і Order&lt;Clothing&gt;
 * — це один і той самий клас Order. Тому, якщо замовлення приходить як Order&lt;? extends Product&gt;
 * або через «сирий» тип (raw type) в обхід перевірок компілятора, неправильний тип товару
 * можна виявити лише явною перевіркою через Class&lt;T&gt;. У такому разі кидається це виключення.
 */
@Getter
public class ProductTypeMismatchException extends OrderProcessingException {

    private static final long serialVersionUID = 1L;

    private final Class<?> expectedType;
    private final Class<?> actualType;

    public ProductTypeMismatchException(Class<?> expectedType, Class<?> actualType) {
        super("Очікувався товар типу " + expectedType.getSimpleName()
                + ", а отримано " + actualType.getSimpleName());
        this.expectedType = expectedType;
        this.actualType = actualType;
    }
}
