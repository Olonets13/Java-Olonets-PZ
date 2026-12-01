/**
 * Модуль обробки замовлень: модель товарів (Product, Electronics, Clothing, Order)
 * і логіка обробки (OrderProcessor та виключення).
 *
 * java.base підключається автоматично, тому "requires java.base" писати не обов'язково.
 */
module order.processing {
    // Lombok потрібен лише під час компіляції (генерує код), тому static
    requires static lombok;

    // Публічний API модуля — ці пакети бачать інші модулі
    exports ua.olonets.order.model;
    exports ua.olonets.order.processing;

    // Пакет ua.olonets.order.processing.internal НЕ експортується:
    // його класи публічні, але поза цим модулем недоступні (контроль доступу JPMS).
}
