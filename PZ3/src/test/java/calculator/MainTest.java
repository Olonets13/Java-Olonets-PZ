package calculator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Перевірка взаємодії з користувачем: повідомлення про помилки зрозумілі,
 * програма не падає, а блок finally спрацьовує для кожного запиту.
 */
class MainTest {

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);

    private String printed() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void testSuccessfulRequest() {
        String result = Main.handleRequest("10", "/", "4", out);

        Assertions.assertEquals("Результат: 10 / 4 = 2.5", result);
        Assertions.assertTrue(printed().contains(Main.FINISHED), "finally має спрацювати і при успіху");
        Assertions.assertTrue(printed().indexOf(result) < printed().indexOf(Main.FINISHED),
                "Повідомлення про завершення має друкуватися після результату");
    }

    @Test
    void testDivisionByZeroMessage() {
        String result = Main.handleRequest("5", "/", "0", out);

        Assertions.assertEquals("Помилка обчислення: Ділення на нуль неможливе", result);
        Assertions.assertTrue(printed().contains(Main.FINISHED), "finally має спрацювати і при помилці");
        Assertions.assertTrue(printed().indexOf(result) < printed().indexOf(Main.FINISHED),
                "Повідомлення про завершення має друкуватися після помилки");
    }

    @Test
    void testStringInsteadOfNumberMessage() {
        String result = Main.handleRequest("abc", "+", "2", out);

        Assertions.assertTrue(result.startsWith("Некоректні вхідні дані:"), result);
        Assertions.assertTrue(result.contains("\"abc\" не є числом"), result);
        Assertions.assertTrue(printed().contains(Main.FINISHED));
    }

    @Test
    void testSecondArgumentIsNotNumber() {
        String result = Main.handleRequest("2", "*", "три", out);

        Assertions.assertTrue(result.contains("\"три\" не є числом"), result);
    }

    @Test
    void testSqrtOfNegativeNumberMessage() {
        String result = Main.handleRequest("-9", "sqrt", null, out);

        Assertions.assertTrue(result.startsWith("Некоректні вхідні дані:"), result);
        Assertions.assertTrue(printed().contains(Main.FINISHED));
    }

    @Test
    void testUnknownOperationMessage() {
        String result = Main.handleRequest("2", "%", "3", out);

        Assertions.assertEquals("Некоректні вхідні дані: Невідома операція: \"%\"", result);
    }

    @Test
    void testWholeDialogue() {
        String input = String.join("\n",
                "7", "+", "8",          // 15
                "5", "/", "0",          // ділення на нуль
                "abc", "*", "2",        // рядок замість числа
                "-16", "sqrt",          // власне виключення; друге число не питається
                "16", "sqrt",           // 4
                "q") + "\n";

        Main.run(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)), out);
        String output = printed();

        Assertions.assertTrue(output.contains("Результат: 7 + 8 = 15"), output);
        Assertions.assertTrue(output.contains("Ділення на нуль неможливе"), output);
        Assertions.assertTrue(output.contains("\"abc\" не є числом"), output);
        Assertions.assertTrue(output.contains("від'ємного числа"), output);
        Assertions.assertTrue(output.contains("Результат: sqrt(16) = 4"), output);
        Assertions.assertEquals(5, countOccurrences(output, Main.FINISHED),
                "finally має спрацювати для кожного з 5 запитів");
        Assertions.assertTrue(output.contains("До побачення!"), output);
    }

    @Test
    void testEndOfInputDoesNotCrash() {
        Main.run(new ByteArrayInputStream("1\n+\n".getBytes(StandardCharsets.UTF_8)), out);

        Assertions.assertTrue(printed().contains("До побачення!"));
    }

    @Test
    void testNumberFormatting() {
        Assertions.assertEquals("5", Main.number(5.0));
        Assertions.assertEquals("-2.5", Main.number(-2.5));
        Assertions.assertEquals("0.3", Main.number(0.1 + 0.2));
    }

    private static int countOccurrences(String text, String part) {
        int count = 0;
        int index = text.indexOf(part);
        while (index >= 0) {
            count++;
            index = text.indexOf(part, index + part.length());
        }
        return count;
    }
}
