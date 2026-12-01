/**
 * Модуль зберігання замовлень.
 */
module order.storage {
    // transitive: API сховища приймає і повертає Order/Product з order.processing,
    // тому кожен, хто підключає order.storage, автоматично бачить і order.processing
    requires transitive order.processing;

    exports ua.olonets.order.storage;
    // ua.olonets.order.storage.internal — не експортується
}
