package ua.olonets.order.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderStatus {
    NEW("Нове"),
    PROCESSING("В обробці"),
    COMPLETED("Виконане"),
    FAILED("Помилка");

    private final String title;
}
