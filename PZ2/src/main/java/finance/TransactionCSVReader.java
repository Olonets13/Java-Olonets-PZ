package finance;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Перетворює рядки CSV на об'єкти {@link Transaction}.
 *
 * Чому абстрактний клас зі статичними методами:
 * клас не має власного стану (полів) — він лише приймає дані і повертає результат.
 * Створювати для цього об'єкт (new TransactionCSVReader()) немає сенсу,
 * тому виклик виглядає так: TransactionCSVReader.readTransactions(path).
 * abstract забороняє new, а приватний конструктор (@NoArgsConstructor(access = PRIVATE))
 * забороняє ще й створити підклас, щоб обійти цю заборону.
 *
 * Задача 1.2*: читання (LineReader) і обробка (parseLines/parseLine) розділені.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class TransactionCSVReader {

    private static final String SEPARATOR = ",";

    // Читання + обробка: джерело може бути URL, файлом або ресурсом
    public static List<Transaction> readTransactions(String location) throws IOException {
        return parseLines(LineReader.readLines(location));
    }

    // Обробка вже прочитаних рядків — не залежить від того, звідки вони взялися
    public static List<Transaction> parseLines(List<String> lines) {
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).replace("﻿", "").trim(); // прибираємо BOM і пробіли
            if (line.isEmpty()) {
                continue;
            }
            try {
                transactions.add(parseLine(line));
            } catch (IllegalArgumentException e) {
                // Перший рядок може бути заголовком "Дата,Сума,Категорія" — його мовчки пропускаємо
                if (i != 0) {
                    System.err.println("Пропущено рядок " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
        return transactions;
    }

    // Один рядок "05-12-2023,-450,Сільпо" -> Transaction
    public static Transaction parseLine(String line) {
        // limit = 3: якщо в описі є кома, вона залишиться частиною опису
        String[] values = line.split(SEPARATOR, 3);
        if (values.length < 3) {
            throw new IllegalArgumentException("очікується 3 значення: \"" + line + "\"");
        }
        double amount;
        try {
            amount = Double.parseDouble(values[1].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("некоректна сума: \"" + values[1] + "\"");
        }
        return new Transaction(values[0].trim(), amount, values[2].trim());
    }
}
