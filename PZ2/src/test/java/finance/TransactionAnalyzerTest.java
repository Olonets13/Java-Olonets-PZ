package finance;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class TransactionAnalyzerTest {

    // Задача 2.2 — з презентації, але без створення екземпляра аналізатора
    @Test
    void testCalculateTotalBalance() {
        Transaction transaction1 = new Transaction("01-01-2023", 100.0, "Дохід");
        Transaction transaction2 = new Transaction("02-01-2023", -50.0, "Витрата");
        Transaction transaction3 = new Transaction("03-01-2023", 150.0, "Дохід");
        List<Transaction> transactions = Arrays.asList(transaction1, transaction2, transaction3);

        double result = TransactionAnalyzer.calculateTotalBalance(transactions);

        Assertions.assertEquals(200.0, result, "Розрахунок загального балансу неправильний");
    }

    @Test
    void testCalculateTotalBalanceOfEmptyList() {
        Assertions.assertEquals(0.0, TransactionAnalyzer.calculateTotalBalance(List.of()));
    }

    // Задача 3.2
    @Test
    void testCountTransactionsByMonth() {
        Transaction transaction1 = new Transaction("01-02-2023", 50.0, "Дохід");
        Transaction transaction2 = new Transaction("15-02-2023", -20.0, "Витрата");
        Transaction transaction3 = new Transaction("05-03-2023", 100.0, "Дохід");
        List<Transaction> transactions = Arrays.asList(transaction1, transaction2, transaction3);

        int countFeb = TransactionAnalyzer.countTransactionsByMonth(transactions, "02-2023");
        int countMar = TransactionAnalyzer.countTransactionsByMonth(transactions, "03-2023");

        Assertions.assertEquals(2, countFeb, "Кількість транзакцій за лютий неправильна");
        Assertions.assertEquals(1, countMar, "Кількість транзакцій за березень неправильна");
    }

    // Самостійна робота: тест на 10 найбільших витрат
    @Test
    void testFindTopExpenses() {
        // 12 витрат від -100 до -1200 і два доходи, які не повинні потрапити в результат
        List<Transaction> transactions = IntStream.rangeClosed(1, 12)
                .mapToObj(i -> new Transaction("01-01-2024", -100.0 * i, "Витрата " + i))
                .collect(Collectors.toList());
        transactions.add(new Transaction("02-01-2024", 50000, "Зарплата"));
        transactions.add(new Transaction("03-01-2024", 10, "Кешбек"));

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(transactions);

        Assertions.assertEquals(10, top.size(), "Має бути рівно 10 витрат");
        Assertions.assertEquals(-1200.0, top.get(0).getAmount(), "Першою має бути найбільша витрата");
        Assertions.assertEquals(-300.0, top.get(9).getAmount(), "Останньою має бути 10-та за величиною");
        Assertions.assertTrue(top.stream().allMatch(Transaction::isExpense), "Доходи не повинні потрапляти в список");
        for (int i = 1; i < top.size(); i++) {
            Assertions.assertTrue(top.get(i - 1).getAmount() <= top.get(i).getAmount(), "Список має бути відсортований");
        }
    }

    @Test
    void testFindTopExpensesWhenLessThanTen() {
        List<Transaction> transactions = List.of(
                new Transaction("01-01-2024", -10, "A"),
                new Transaction("01-01-2024", -30, "B"),
                new Transaction("01-01-2024", 100, "C"));

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(transactions);

        Assertions.assertEquals(2, top.size());
        Assertions.assertEquals("B", top.get(0).getDescription());
    }

    // Самостійна робота: найбільша і найменша витрата за період
    @Test
    void testLargestAndSmallestExpenseInPeriod() {
        List<Transaction> transactions = List.of(
                new Transaction("30-11-2023", -9999, "Поза періодом"),
                new Transaction("05-12-2023", -450, "Сільпо"),
                new Transaction("10-12-2023", 8000, "Зарплата"),
                new Transaction("14-12-2023", -3200, "Оренда"),
                new Transaction("18-12-2023", -200, "Кав'ярня"),
                new Transaction("01-01-2024", -1, "Поза періодом"));
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);

        Optional<Transaction> largest = TransactionAnalyzer.findLargestExpense(transactions, from, to);
        Optional<Transaction> smallest = TransactionAnalyzer.findSmallestExpense(transactions, from, to);

        Assertions.assertEquals("Оренда", largest.orElseThrow().getDescription());
        Assertions.assertEquals("Кав'ярня", smallest.orElseThrow().getDescription());
        // Той самий результат, якщо період задано місяцем
        Assertions.assertEquals(largest, TransactionAnalyzer.findLargestExpense(transactions, "12-2023"));
        Assertions.assertEquals(smallest, TransactionAnalyzer.findSmallestExpense(transactions, "12-2023"));
    }

    @Test
    void testNoExpensesInPeriod() {
        List<Transaction> transactions = List.of(new Transaction("10-12-2023", 8000, "Зарплата"));

        Assertions.assertTrue(TransactionAnalyzer.findLargestExpense(transactions, "12-2023").isEmpty());
        Assertions.assertTrue(TransactionAnalyzer.findSmallestExpense(transactions, "01-2024").isEmpty());
    }

    @Test
    void testExpensesByCategory() {
        List<Transaction> transactions = List.of(
                new Transaction("05-12-2023", -450, "Сільпо"),
                new Transaction("05-01-2024", -550, "Сільпо"),
                new Transaction("07-12-2023", -2000, "Аптека"),
                new Transaction("10-12-2023", 8000, "Зарплата"));

        Map<String, Double> byCategory = TransactionAnalyzer.getExpensesByCategory(transactions);

        Assertions.assertEquals(List.of("Аптека", "Сільпо"), List.copyOf(byCategory.keySet()),
                "Категорії мають бути відсортовані за сумою, доходи не враховуються");
        Assertions.assertEquals(1000.0, (double) byCategory.get("Сільпо"));
        Assertions.assertEquals(2000.0, (double) byCategory.get("Аптека"));
    }

    @Test
    void testExpensesByMonth() {
        List<Transaction> transactions = List.of(
                new Transaction("05-01-2024", -500, "A"),
                new Transaction("05-12-2023", -450, "B"),
                new Transaction("20-12-2023", -50, "C"),
                new Transaction("10-12-2023", 8000, "Зарплата"));

        Map<YearMonth, Double> byMonth = TransactionAnalyzer.getExpensesByMonth(transactions);

        Assertions.assertEquals(List.of(YearMonth.of(2023, 12), YearMonth.of(2024, 1)), List.copyOf(byMonth.keySet()),
                "Місяці мають іти в хронологічному порядку");
        Assertions.assertEquals(500.0, (double) byMonth.get(YearMonth.of(2023, 12)));
        Assertions.assertEquals(500.0, (double) byMonth.get(YearMonth.of(2024, 1)));
    }
}
