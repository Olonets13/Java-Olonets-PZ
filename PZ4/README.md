# ПЗ 4. Багатопотокова система управління замовленнями

Узагальнення (Generics), лямбда-вирази, посилання на методи, модулі Java (JPMS), багатопоточність,
Lombok `@Builder`, JavaFaker.

## Структура: 4 модулі

```
PZ4/                          батьківський Maven-проєкт (packaging pom)
├── order-processing/         module order.processing   — модель товарів + обробка замовлень
├── order-storage/            module order.storage      — зберігання замовлень
├── order-concurrency/        module order.concurrency  — управління потоками
└── order-app/                module order.app          — запуск, генерація даних (JavaFaker)
```

Залежності між модулями (стрілка — `requires`):

```
order.app ──► order.storage ─────► order.processing
    │    └──► order.concurrency ──►        ▲
    └──────────────────────────────────────┘
    └──► javafaker (автоматичний модуль)
```

| Модуль | exports (публічний API) | Не експортується (внутрішнє) |
|--------|-------------------------|------------------------------|
| `order.processing` | `ua.olonets.order.model`, `ua.olonets.order.processing` | `...processing.internal` — `DiscountPolicy`, `OrderValidator` |
| `order.storage` | `ua.olonets.order.storage` | `...storage.internal` — `TypeIndex` |
| `order.concurrency` | `ua.olonets.order.concurrency` | `...concurrency.internal` — `NamedThreadFactory` |
| `order.app` | — (кінцевий модуль) | `Main`, `OrderGenerator` |

**Контроль доступу.** Класи в пакетах `internal` оголошені як `public`, бо ними користуються інші пакети
того ж модуля. Але з інших модулів їх не можна навіть імпортувати:

```
error: package ua.olonets.order.processing.internal is not visible
  (package ua.olonets.order.processing.internal is declared in module order.processing, which does not export it)
```

**`requires transitive`.** `order.storage` і `order.concurrency` повертають у своїх методах `Order`/`Product`,
тому підключають `order.processing` транзитивно: хто підключив сховище, автоматично бачить і модель.

**`requires static lombok`.** Lombok потрібен лише під час компіляції, під час виконання — ні.

**`requires javafaker`.** JavaFaker не має `module-info`, тому це «автоматичний модуль»:
ім'я береться з назви jar-файлу (`javafaker-1.0.2.jar` → `javafaker`).

## Де що використано

| Вимога | Де |
|--------|-----|
| Клас обробки з Generics | `OrderProcessor<T extends Product>` |
| Обмеження `extends` | `Order<T extends Product>`, `OrderStorage<T extends Product>`, `<S extends T> findByType(Class<S>)`, `ProcessingResult<T extends Product>` |
| Wildcards | `Order<? extends Product>` у `Orders.totalPrice`, `OrderProcessor.processOrder`, `OrderStorage.save` |
| Виключення для узагальнених типів | `ProductTypeMismatchException`: через стирання типів (type erasure) неправильний тип товару ловиться перевіркою `Class<T>` — і в `accept()`, і при обході через raw type |
| Інші виключення | `OrderProcessingException` (база), `InvalidOrderException`; помилки в потоках → `exceptionally()` |
| `@Builder` для Clothing/Electronics | `@Builder` на конструкторі — так білдер містить і поля батьківського `Product` |
| JavaFaker | `OrderGenerator`: імена покупців, міста, ціни, кількість, вибір брендів/розмірів/матеріалів |
| Лямбда-вирази | `Runnable saveElectronics = () -> ...`, завдання для пулу `() -> handler.apply(order)`, фільтри `order -> ...`, правила знижок і валідації |
| Посилання на методи | `electronicsProcessor::process`, `OrderProcessor::processOrder`, `storage::save`, `generator::randomElectronics`, `Order::getTotalPrice`, `CompletableFuture::join` |
| Багатопоточність | `OrderDispatcher`: `ExecutorService` + `CompletableFuture`; збереження з двох потоків `Thread`; `ConcurrentHashMap`, `AtomicInteger`/`AtomicLong`, `volatile`, `synchronized` у `ProcessingStatistics` |
| Інші анотації Lombok | `@Getter`, `@Setter`, `@ToString(callSuper = true)`, `@StandardException`, `@RequiredArgsConstructor`, `@NoArgsConstructor(access = PRIVATE)` |

## Запуск

**IntelliJ IDEA:** File → Open → папка `PZ4` (саме вона, з батьківським `pom.xml`) → дочекатися імпорту Maven →
запустити `order-app/src/main/java/ua/olonets/order/app/Main`.

**Термінал** (з папки `PZ4`):

```bash
mvn test                                   # тести всіх модулів
mvn -q install -DskipTests                 # зібрати модулі
mvn -q -pl order-app exec:java             # запустити
mvn -q -pl order-app exec:java -Dexec.args="42"   # з фіксованим seed — ті самі дані щоразу
```

## Приклад виводу (скорочено)

```
=== 3. Паралельна обробка (4 потоки) ===
  [worker-1] #1  Смартфон HW-405              4 шт. ->  163024.07 грн (знижка 5%)
  [worker-2] #2  Смартфон EW-039              3 шт. ->   29610.25 грн (знижка 5%)
  ...
  [worker-4] #13 ПОМИЛКА: Замовлення #13: кількість має бути більшою за нуль

  Статистика: оброблено 13 (успішно 12, з помилкою 1), виручка 510257.22 грн, потоки [worker-1, worker-2, worker-3, worker-4]

=== 4. Обробка виключень узагальнених типів ===
  ProductTypeMismatchException: Очікувався товар типу Electronics, а отримано Clothing
  Raw type: Очікувався товар типу Electronics, а отримано Clothing
```
