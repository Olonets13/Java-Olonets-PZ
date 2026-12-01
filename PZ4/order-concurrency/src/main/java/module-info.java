/**
 * Модуль управління потоками: пул потоків, асинхронна обробка, синхронізована статистика.
 * Від зберігання не залежить — працює з будь-яким списком замовлень і будь-яким обробником.
 */
module order.concurrency {
    requires transitive order.processing; // у публічних методах є Order, Product, ProcessingResult

    exports ua.olonets.order.concurrency;
    // ua.olonets.order.concurrency.internal (фабрика потоків) — не експортується
}
