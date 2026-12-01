package finance;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Аналіз списку транзакцій.
 *
 * У презентації список передавався в конструктор і зберігався в полі,
 * тобто на кожен список створювався новий об'єкт-аналізатор.
 * Тут список передається прямо в метод: TransactionAnalyzer.calculateTotalBalance(transactions).
 * Об'єкт не потрібен, бо в класі немає стану — лише константи-форматери.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class TransactionAnalyzer {

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");
    public static final int DEFAULT_TOP_LIMIT = 10;

    // Задача 2. Загальний баланс
    public static double calculateTotalBalance(List<Transaction> transactions) {
        double balance = 0;
        for (Transaction transaction : transactions) {
            balance += transaction.getAmount();
        }
        return balance;
    }

    // Задача 3. Кількість транзакцій за місяць, monthYear у форматі "MM-yyyy"
    public static int countTransactionsByMonth(List<Transaction> transactions, String monthYear) {
        YearMonth target = YearMonth.parse(monthYear, MONTH_FORMAT);
        int count = 0;
        for (Transaction transaction : transactions) {
            if (YearMonth.from(parseDate(transaction)).equals(target)) {
                count++;
            }
        }
        return count;
    }

    // Задача 5. 10 найбільших витрат
    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return findTopExpenses(transactions, DEFAULT_TOP_LIMIT);
    }

    public static List<Transaction> findTopExpenses(List<Transaction> transactions, int limit) {
        return transactions.stream()
                .filter(Transaction::isExpense)                           // лише витрати
                .sorted(Comparator.comparingDouble(Transaction::getAmount)) // -9100 раніше за -500
                .limit(limit)
                .collect(Collectors.toList());
    }

    // ---------- Самостійна робота ----------

    // Транзакції за період [from; to] включно
    public static List<Transaction> filterByPeriod(List<Transaction> transactions, LocalDate from, LocalDate to) {
        return transactions.stream()
                .filter(t -> {
                    LocalDate date = parseDate(t);
                    return !date.isBefore(from) && !date.isAfter(to);
                })
                .collect(Collectors.toList());
    }

    // Найбільша витрата за період (найбільша за модулем, тобто найменше від'ємне число)
    public static Optional<Transaction> findLargestExpense(List<Transaction> transactions, LocalDate from, LocalDate to) {
        return filterByPeriod(transactions, from, to).stream()
                .filter(Transaction::isExpense)
                .min(Comparator.comparingDouble(Transaction::getAmount));
    }

    // Найменша витрата за період (найближча до нуля)
    public static Optional<Transaction> findSmallestExpense(List<Transaction> transactions, LocalDate from, LocalDate to) {
        return filterByPeriod(transactions, from, to).stream()
                .filter(Transaction::isExpense)
                .max(Comparator.comparingDouble(Transaction::getAmount));
    }

    // Те саме, але період задається місяцем "MM-yyyy"
    public static Optional<Transaction> findLargestExpense(List<Transaction> transactions, String monthYear) {
        YearMonth month = YearMonth.parse(monthYear, MONTH_FORMAT);
        return findLargestExpense(transactions, month.atDay(1), month.atEndOfMonth());
    }

    public static Optional<Transaction> findSmallestExpense(List<Transaction> transactions, String monthYear) {
        YearMonth month = YearMonth.parse(monthYear, MONTH_FORMAT);
        return findSmallestExpense(transactions, month.atDay(1), month.atEndOfMonth());
    }

    // Сумарні витрати по категоріях (додатні числа), від більших до менших
    public static Map<String, Double> getExpensesByCategory(List<Transaction> transactions) {
        Map<String, Double> totals = transactions.stream()
                .filter(Transaction::isExpense)
                .collect(Collectors.groupingBy(Transaction::getDescription,
                        Collectors.summingDouble(t -> -t.getAmount())));
        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    // Сумарні витрати по місяцях, у хронологічному порядку
    public static Map<YearMonth, Double> getExpensesByMonth(List<Transaction> transactions) {
        return transactions.stream()
                .filter(Transaction::isExpense)
                .collect(Collectors.groupingBy(t -> YearMonth.from(parseDate(t)),
                        TreeMap::new,
                        Collectors.summingDouble(t -> -t.getAmount())));
    }

    public static LocalDate parseDate(Transaction transaction) {
        return LocalDate.parse(transaction.getDate(), DATE_FORMAT);
    }
}
