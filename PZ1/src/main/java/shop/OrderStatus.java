package shop;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Статус замовлення. Замість довільного рядка — фіксований набір значень.
 * @RequiredArgsConstructor створює конструктор для final-поля title,
 * @Getter — метод getTitle().
 */
@Getter
@RequiredArgsConstructor
public enum OrderStatus {
    NEW("Нове"),
    PAID("Оплачене"),
    SHIPPED("Відправлене");

    private final String title;
}
