# ПЗ 2. Фінансовий аналізатор — аналіз банківських транзакцій у форматі CSV

Програма читає транзакції з CSV-файлу (`https://informer.com.ua/dut/java/pr2.csv`) і будує звіти:
загальний баланс, кількість транзакцій за місяць, 10 найбільших витрат, витрати по категоріях і місяцях.

## Класи

| Клас | Призначення | Тип |
|------|-------------|-----|
| `Transaction` | модель транзакції (дата, сума, опис) | Lombok `@Data @NoArgsConstructor @AllArgsConstructor` |
| `LineReader` | читання рядків з будь-якого джерела: URL, файл, ресурс | абстрактний, статичні методи |
| `TransactionCSVReader` | перетворення рядків CSV на `Transaction` | абстрактний, статичні методи |
| `TransactionAnalyzer` | розрахунки: баланс, місяць, топ витрат, періоди, категорії | абстрактний, статичні методи |
| `TransactionReportGenerator` | виведення звітів і текстових діаграм | абстрактний, статичні методи |
| `Main` | запуск | — |

### Чому абстрактні класи зі статичними методами

`TransactionCSVReader`, `TransactionAnalyzer`, `TransactionReportGenerator` не мають власного стану:
вони отримують дані через параметри і повертають результат. Створювати для цього об'єкти
(`new TransactionAnalyzer(transactions)`) зайве, тому:

- `abstract` — забороняє `new TransactionAnalyzer()`;
- приватний конструктор через Lombok `@NoArgsConstructor(access = AccessLevel.PRIVATE)` — забороняє
  ще й обійти заборону через підклас (`new TransactionAnalyzer() {}`);
- виклик виглядає як `TransactionAnalyzer.calculateTotalBalance(transactions)`.

### Задача 1.2* — розділення читання та обробки

`LineReader` лише повертає рядки і не знає, що в них. `TransactionCSVReader.parseLines()` лише обробляє рядки
і не знає, звідки вони взялися. Нове джерело даних → змінюється тільки `LineReader`;
новий формат → тільки парсер.

## Самостійна робота

- [x] Тест читання даних із CSV — `TransactionCSVReaderTest`
- [x] Тест на 10 найбільших витрат — `TransactionAnalyzerTest.testFindTopExpenses`
- [x] Найбільша і найменша витрата за період — `findLargestExpense` / `findSmallestExpense` (період датами або місяцем `MM-yyyy`)
- [x] Текстовий звіт витрат по категоріях і по місяцях, `*` = 1000 грн — `printCategoryReport` / `printMonthlyReport`

## Запуск

В IntelliJ IDEA: відкрити папку `PZ2` → запустити `finance.Main`, тести — правою кнопкою на `src/test/java` → Run All Tests.

З терміналу:

```bash
mvn test                  # тести
mvn -q compile exec:java  # програма
```

Якщо сайт з CSV недоступний, програма бере копію файлу з `src/main/resources/pr2.csv`.
Можна передати свій файл: `mvn -q compile exec:java -Dexec.args="/шлях/до/файлу.csv"`.
