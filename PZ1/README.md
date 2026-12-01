# ПЗ 1. Основи Java — «Інтернет-магазин на Java»

Консольна програма, що імітує роботу інтернет-магазину: каталог товарів, кошик, оформлення замовлень.

## Класи

| Клас | Призначення | Що генерує Lombok |
|------|-------------|-------------------|
| `Product` | товар (id, назва, ціна, опис, категорія) | `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode` |
| `Category` | категорія товару | `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode` |
| `Cart` | кошик | `@NoArgsConstructor` (гетер списку ручний — повертає копію) |
| `Order` | замовлення з кошика | `@Getter`, `@Setter` тільки для статусу |
| `OrderStatus` | статус замовлення (enum) | `@Getter @RequiredArgsConstructor` |
| `Catalog` | каталог + пошук | `@Getter` |
| `Main` | консольне меню | — |
| `HelloWorld` | перша програма | — |

## Самостійна робота

- [x] Видалення товарів з кошика (пункт меню 4)
- [x] Історія замовлень користувача (пункт меню 6)
- [x] Пошук товарів за назвою (7) та за категорією (8)

## Запуск

В IntelliJ IDEA: відкрити папку `PZ1` → запустити `shop.Main`.

З терміналу:

```bash
mvn -q compile exec:java
```
