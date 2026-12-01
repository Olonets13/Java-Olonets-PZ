package calculator;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Калькулятор базових арифметичних операцій.
 *
 * Як і класи в ПЗ2, калькулятор не має стану, тому всі методи статичні,
 * а створити об'єкт неможливо: abstract + приватний конструктор від Lombok.
 * Виклик: Calculator.divide(10, 2).
 *
 * Кожен метод перевіряє вхідні дані:
 *   - NaN і нескінченність      -> InvalidInputException (власне виключення);
 *   - ділення на нуль           -> ArithmeticException;
 *   - корінь з від'ємного числа -> InvalidInputException;
 *   - результат не вміщується в double (переповнення) -> ArithmeticException.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class Calculator {

    public static double add(double a, double b) throws InvalidInputException {
        validate(a, b);
        return checkResult(a + b);
    }

    public static double subtract(double a, double b) throws InvalidInputException {
        validate(a, b);
        return checkResult(a - b);
    }

    public static double multiply(double a, double b) throws InvalidInputException {
        validate(a, b);
        return checkResult(a * b);
    }

    /**
     * Для double Java НЕ кидає виключення при діленні на нуль, а повертає Infinity або NaN.
     * Тому перевіряємо дільник самі і кидаємо ArithmeticException.
     */
    public static double divide(double a, double b) throws InvalidInputException {
        validate(a, b);
        if (b == 0) {
            throw new ArithmeticException("Ділення на нуль неможливе");
        }
        return checkResult(a / b);
    }

    // Квадратний корінь: число не може бути від'ємним
    public static double sqrt(double a) throws InvalidInputException {
        validate(a);
        if (a < 0) {
            throw new InvalidInputException("Квадратний корінь з від'ємного числа (" + a + ") не існує серед дійсних чисел");
        }
        return Math.sqrt(a);
    }

    // Піднесення до степеня: 0 у від'ємному степені — це ділення на нуль
    public static double power(double base, double exponent) throws InvalidInputException {
        validate(base, exponent);
        if (base == 0 && exponent < 0) {
            throw new ArithmeticException("0 у від'ємному степені — це ділення на нуль");
        }
        if (base < 0 && exponent != Math.rint(exponent)) {
            throw new InvalidInputException("Від'ємне число не можна підносити до дробового степеня");
        }
        return checkResult(Math.pow(base, exponent));
    }

    // ---------- Перевірки ----------

    private static void validate(double... values) throws InvalidInputException {
        for (double value : values) {
            if (Double.isNaN(value)) {
                throw new InvalidInputException("Значення не є числом (NaN)");
            }
            if (Double.isInfinite(value)) {
                throw new InvalidInputException("Нескінченність не може бути вхідним значенням");
            }
        }
    }

    private static double checkResult(double result) {
        if (Double.isInfinite(result) || Double.isNaN(result)) {
            throw new ArithmeticException("Результат виходить за межі допустимих значень (переповнення)");
        }
        return result;
    }
}
