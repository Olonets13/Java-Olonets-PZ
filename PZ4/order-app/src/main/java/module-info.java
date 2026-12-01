/**
 * Модуль запуску: генерує замовлення і зводить разом обробку, зберігання і потоки.
 * Нічого не експортує — це кінцевий споживач інших модулів.
 */
module order.app {
    requires order.processing;   // вже доступний транзитивно через storage і concurrency, але вказуємо явно
    requires order.storage;
    requires order.concurrency;

    // JavaFaker не має module-info, тому підключається як «автоматичний модуль»:
    // ім'я модуля Java бере з назви jar-файлу (javafaker-1.0.2.jar -> javafaker)
    requires javafaker;
}
