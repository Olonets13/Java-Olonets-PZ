package calculator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Невірні вхідні дані: рядки замість чисел.
 */
class InputParserTest {

    @Test
    void testValidNumbers() throws InvalidInputException {
        Assertions.assertEquals(42.0, InputParser.parseNumber("42"), 0);
        Assertions.assertEquals(-3.5, InputParser.parseNumber(" -3.5 "), 0);
        Assertions.assertEquals(2.5, InputParser.parseNumber("2,5"), 0, "Кома теж має працювати як десятковий роздільник");
        Assertions.assertEquals(1000.0, InputParser.parseNumber("1e3"), 0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "десять", "12abc", "1.2.3", "--5", "two"})
    void testStringsInsteadOfNumbersThrowInvalidInputException(String input) {
        InvalidInputException e = Assertions.assertThrows(InvalidInputException.class,
                () -> InputParser.parseNumber(input));
        Assertions.assertTrue(e.getMessage().contains("не є числом"), e.getMessage());
        // Початкова причина зберігається
        Assertions.assertTrue(e.getCause() instanceof NumberFormatException, "Причиною має бути NumberFormatException");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void testEmptyInputThrowsInvalidInputException(String input) {
        Assertions.assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(input));
    }

    @Test
    void testNullInputThrowsInvalidInputException() {
        Assertions.assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"NaN", "Infinity", "-Infinity", "1e400"})
    void testNonFiniteValuesThrowInvalidInputException(String input) {
        // Double.parseDouble приймає ці рядки, але калькулятор — ні
        Assertions.assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(input));
    }
}
