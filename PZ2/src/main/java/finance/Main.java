package finance;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Головний клас: лише запускає читання, аналіз і звіти.
 * Жодного new для TransactionCSVReader / TransactionAnalyzer / TransactionReportGenerator —
 * усі виклики статичні.
 *
 * Джерело можна передати аргументом: шлях до файлу або URL.
 */
public class Main {

    private static final String DEFAULT_URL = "https://informer.com.ua/dut/java/pr2.csv";
    private static final String LOCAL_COPY = LineReader.CLASSPATH_PREFIX + "pr2.csv";

    public static void main(String[] args) {
        String source = args.length > 0 ? args[0] : DEFAULT_URL;
        List<Transaction> transactions = load(source);

        System.out.println("Прочитано транзакцій: " + transactions.size());
        System.out.println();

        // Задачі 2-5
        TransactionReportGenerator.printBalanceReport(
                TransactionAnalyzer.calculateTotalBalance(transactions));

        String monthYear = "01-2024";
        TransactionReportGenerator.printTransactionsCountByMonth(monthYear,
                TransactionAnalyzer.countTransactionsByMonth(transactions, monthYear));
        System.out.println();

        TransactionReportGenerator.printTopExpensesReport(
                TransactionAnalyzer.findTopExpenses(transactions));
        System.out.println();

        // Самостійна робота: найбільша і найменша витрата за період
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);
        TransactionReportGenerator.printExpenseRangeReport(from, to,
                TransactionAnalyzer.findLargestExpense(transactions, from, to),
                TransactionAnalyzer.findSmallestExpense(transactions, from, to));

        TransactionReportGenerator.printExpenseRangeReport(monthYear,
                TransactionAnalyzer.findLargestExpense(transactions, monthYear),
                TransactionAnalyzer.findSmallestExpense(transactions, monthYear));
        System.out.println();

        // Самостійна робота: текстові діаграми
        TransactionReportGenerator.printCategoryReport(
                TransactionAnalyzer.getExpensesByCategory(transactions));
        System.out.println();
        TransactionReportGenerator.printMonthlyReport(
                TransactionAnalyzer.getExpensesByMonth(transactions));
    }

    // Якщо сайт недоступний — беремо копію файлу, що лежить у src/main/resources
    private static List<Transaction> load(String source) {
        try {
            return TransactionCSVReader.readTransactions(source);
        } catch (IOException e) {
            System.err.println("Не вдалося прочитати " + source + " (" + e.getMessage() + ")");
            System.err.println("Використовую локальну копію pr2.csv");
            try {
                return TransactionCSVReader.readTransactions(LOCAL_COPY);
            } catch (IOException ex) {
                throw new IllegalStateException("Не вдалося прочитати навіть локальну копію", ex);
            }
        }
    }
}
