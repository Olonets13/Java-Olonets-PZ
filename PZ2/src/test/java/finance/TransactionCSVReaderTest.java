package finance;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Самостійна робота: тести читання даних із CSV.
 * Тести не ходять в інтернет — це робить їх швидкими і стабільними.
 */
class TransactionCSVReaderTest {

    @Test
    void shouldParseOneCorrectLine() {
        Transaction t = TransactionCSVReader.parseLine("05-12-2023,-450,Сільпо");

        Assertions.assertEquals(new Transaction("05-12-2023", -450.0, "Сільпо"), t);
    }

    @Test
    void shouldKeepCommaInsideDescription() {
        Transaction t = TransactionCSVReader.parseLine("05-12-2023,-450,Продукти, побутова хімія");

        Assertions.assertEquals("Продукти, побутова хімія", t.getDescription());
    }

    @Test
    void shouldRejectLineWithWrongAmount() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> TransactionCSVReader.parseLine("05-12-2023,багато,Сільпо"));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> TransactionCSVReader.parseLine("05-12-2023,-450"));
    }

    @Test
    void shouldSkipHeaderAndEmptyLines() {
        List<String> lines = List.of(
                "Дата,Сума,Категорія",
                "05-12-2023,-450,Сільпо",
                "",
                "10-12-2023,8000,Зарплата");

        List<Transaction> transactions = TransactionCSVReader.parseLines(lines);

        Assertions.assertEquals(2, transactions.size());
        Assertions.assertEquals(8000.0, transactions.get(1).getAmount());
    }

    @Test
    void shouldReadTransactionsFromFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("test.csv");
        Files.writeString(file,
                "﻿05-12-2023,-450,Сільпо\n07-12-2023,-120,Аптека\n10-12-2023,8000,Зарплата\n",
                StandardCharsets.UTF_8);

        List<Transaction> transactions = TransactionCSVReader.readTransactions(file.toString());

        Assertions.assertEquals(3, transactions.size());
        Assertions.assertEquals("05-12-2023", transactions.get(0).getDate(), "BOM на початку файлу має ігноруватися");
        Assertions.assertEquals("Аптека", transactions.get(1).getDescription());
        Assertions.assertEquals(7430.0, TransactionAnalyzer.calculateTotalBalance(transactions));
    }

    @Test
    void shouldReadBundledCopyOfCourseFile() throws IOException {
        List<Transaction> transactions = TransactionCSVReader.readTransactions("classpath:pr2.csv");

        Assertions.assertEquals(26, transactions.size());
        Assertions.assertEquals(13, TransactionAnalyzer.countTransactionsByMonth(transactions, "01-2024"));
    }

    @Test
    void shouldFailOnMissingFile() {
        Assertions.assertThrows(IOException.class,
                () -> TransactionCSVReader.readTransactions("no-such-file.csv"));
    }
}
