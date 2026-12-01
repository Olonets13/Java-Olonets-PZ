package calculator;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Перетворення тексту, введеного користувачем, на число.
 * Якщо введено не число (наприклад, "abc") — кидає власне InvalidInputException
 * з NumberFormatException всередині як причиною (cause).
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class InputParser {

    public static double parseNumber(String input) throws InvalidInputException {
        if (input == null || input.isBlank()) {
            throw new InvalidInputException("Число не введено");
        }
        // Дозволяємо і крапку, і кому: "2.5" та "2,5"
        String normalized = input.trim().replace(',', '.');
        double value;
        try {
            value = Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("\"" + input.trim() + "\" не є числом", e);
        }
        // Double.parseDouble приймає "NaN" та "Infinity" — для калькулятора це некоректний ввід
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new InvalidInputException("\"" + input.trim() + "\" не є скінченним числом");
        }
        return value;
    }
}
