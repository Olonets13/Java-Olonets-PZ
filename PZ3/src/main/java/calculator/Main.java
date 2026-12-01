package calculator;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Консольна взаємодія з користувачем.
 * Користувач вводить перше число, операцію і друге число (для кореня — лише одне число).
 * Кожен запит обробляється в try-catch-finally; finally повідомляє про завершення обробки.
 * Для виходу введіть q.
 */
public class Main {

    public static final String EXIT = "q";
    public static final String FINISHED = "Обробку запиту завершено.";

    public static void main(String[] args) {
        run(System.in, System.out);
    }

    /**
     * Основний цикл. Потоки вводу і виводу передаються параметрами,
     * щоб у тестах можна було «ввести» дані рядком і перевірити, що надрукувала програма.
     */
    public static void run(InputStream in, PrintStream out) {
        Scanner scanner = new Scanner(in);
        out.println("Калькулятор. Операції: " + Operation.help());
        out.println("Для виходу введіть " + EXIT + ".");

        while (true) {
            out.println();
            String first = ask(scanner, out, "Перше число: ");
            if (first == null || first.trim().equalsIgnoreCase(EXIT)) {
                break;
            }
            String operation = ask(scanner, out, "Операція: ");
            if (operation == null) {
                break;
            }
            String second = null;
            if (!isUnaryOperation(operation)) {
                second = ask(scanner, out, "Друге число: ");
                if (second == null) {
                    break;
                }
            }
            handleRequest(first, operation, second, out);
        }
        out.println("До побачення!");
    }

    /**
     * Обробляє один запит: друкує результат або зрозуміле повідомлення про помилку
     * і повертає цей самий рядок (зручно для тестів).
     * Блок finally виконується завжди — і після успішного обчислення, і після будь-якої помилки —
     * тому повідомлення про завершення друкується останнім.
     */
    public static String handleRequest(String first, String operationText, String second, PrintStream out) {
        try {
            Operation operation = Operation.fromSymbol(operationText);
            double a = InputParser.parseNumber(first);
            double b = operation.isUnary() ? 0 : InputParser.parseNumber(second);
            double result = operation.apply(a, b);
            return report(out, "Результат: " + format(operation, a, b, result));
        } catch (ArithmeticException e) {
            return report(out, "Помилка обчислення: " + e.getMessage());
        } catch (InvalidInputException e) {
            return report(out, "Некоректні вхідні дані: " + e.getMessage());
        } catch (Exception e) {
            // Запасний варіант для непередбачених помилок, щоб програма не завершувалась аварійно
            return report(out, "Неочікувана помилка: " + e);
        } finally {
            out.println(FINISHED);
        }
    }

    // ---------- Допоміжні методи ----------

    private static String report(PrintStream out, String message) {
        out.println(message);
        return message;
    }

    private static String ask(Scanner scanner, PrintStream out, String prompt) {
        out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine() : null; // null — кінець вводу
    }

    private static boolean isUnaryOperation(String text) {
        try {
            return Operation.fromSymbol(text).isUnary();
        } catch (InvalidInputException e) {
            return false; // невідому операцію повідомимо пізніше, у handleRequest
        }
    }

    private static String format(Operation operation, double a, double b, double result) {
        if (operation.isUnary()) {
            return operation.getSymbol() + "(" + number(a) + ") = " + number(result);
        }
        return number(a) + " " + operation.getSymbol() + " " + number(b) + " = " + number(result);
    }

    // 5.0 -> "5", 2.5 -> "2.5", 0.1 + 0.2 -> "0.3" (до 10 знаків після коми)
    static String number(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return new java.math.BigDecimal(value).setScale(10, java.math.RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
    }
}
