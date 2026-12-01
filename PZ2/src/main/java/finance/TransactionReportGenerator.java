package finance;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Виведення звітів у консоль.
 * Стану немає, тому методи статичні: TransactionReportGenerator.printBalanceReport(balance).
 *
 * Для текстових діаграм є пара методів: build...() повертає рядок (його легко перевірити тестом),
 * print...() просто друкує цей рядок.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class TransactionReportGenerator {

    public static final double DEFAULT_UNIT = 1000; // 1 символ = 1000 грн
    public static final char BAR_SYMBOL = '*';

    // Задача 4
    public static void printBalanceReport(double totalBalance) {
        System.out.println("Загальний баланс: " + money(totalBalance));
    }

    public static void printTransactionsCountByMonth(String monthYear, int count) {
        System.out.println("Кількість транзакцій за " + monthYear + ": " + count);
    }

    // Задача 5
    public static void printTopExpensesReport(List<Transaction> topExpenses) {
        System.out.println(topExpenses.size() + " найбільших витрат:");
        int i = 1;
        for (Transaction expense : topExpenses) {
            System.out.printf("%2d. %s  %s: %s%n", i++, expense.getDate(), expense.getDescription(),
                    money(expense.getAmount()));
        }
    }

    // ---------- Самостійна робота ----------

    public static void printExpenseRangeReport(String periodTitle,
                                               Optional<Transaction> largest,
                                               Optional<Transaction> smallest) {
        System.out.println("Витрати за період " + periodTitle + ":");
        System.out.println("  найбільша: " + largest.map(TransactionReportGenerator::describe).orElse("немає витрат"));
        System.out.println("  найменша:  " + smallest.map(TransactionReportGenerator::describe).orElse("немає витрат"));
    }

    public static void printExpenseRangeReport(LocalDate from, LocalDate to,
                                               Optional<Transaction> largest,
                                               Optional<Transaction> smallest) {
        printExpenseRangeReport(from.format(TransactionAnalyzer.DATE_FORMAT) + " — "
                + to.format(TransactionAnalyzer.DATE_FORMAT), largest, smallest);
    }

    public static void printCategoryReport(Map<String, Double> expensesByCategory) {
        System.out.print(buildCategoryReport(expensesByCategory, DEFAULT_UNIT));
    }

    public static void printMonthlyReport(Map<YearMonth, Double> expensesByMonth) {
        System.out.print(buildMonthlyReport(expensesByMonth, DEFAULT_UNIT));
    }

    public static String buildCategoryReport(Map<String, Double> expensesByCategory, double unit) {
        StringBuilder sb = new StringBuilder("Витрати по категоріях (" + BAR_SYMBOL + " = " + money(unit) + " грн):\n");
        int width = maxLength(expensesByCategory.keySet().stream().map(String::length).toList());
        for (Map.Entry<String, Double> entry : expensesByCategory.entrySet()) {
            appendBarLine(sb, entry.getKey(), width, entry.getValue(), unit);
        }
        return sb.toString();
    }

    public static String buildMonthlyReport(Map<YearMonth, Double> expensesByMonth, double unit) {
        StringBuilder sb = new StringBuilder("Витрати по місяцях (" + BAR_SYMBOL + " = " + money(unit) + " грн):\n");
        for (Map.Entry<YearMonth, Double> entry : expensesByMonth.entrySet()) {
            appendBarLine(sb, entry.getKey().format(TransactionAnalyzer.MONTH_FORMAT), 7, entry.getValue(), unit);
        }
        return sb.toString();
    }

    /**
     * Скільки символів малювати для суми: округлення до найближчого цілого,
     * але будь-яка ненульова витрата отримує хоча б один символ, щоб не «зникнути» з діаграми.
     */
    public static int barLength(double amount, double unit) {
        int length = (int) Math.round(amount / unit);
        return (length == 0 && amount > 0) ? 1 : length;
    }

    // ---------- Допоміжні методи ----------

    private static void appendBarLine(StringBuilder sb, String label, int width, double amount, double unit) {
        sb.append(String.format("  %-" + width + "s | %s %s%n",
                label, String.valueOf(BAR_SYMBOL).repeat(barLength(amount, unit)), money(amount)));
    }

    private static int maxLength(List<Integer> lengths) {
        int max = 1;
        for (int length : lengths) {
            max = Math.max(max, length);
        }
        return max;
    }

    private static String describe(Transaction t) {
        return t.getDate() + " " + t.getDescription() + " " + money(t.getAmount());
    }

    private static String money(double value) {
        return String.format("%.2f", value);
    }
}
