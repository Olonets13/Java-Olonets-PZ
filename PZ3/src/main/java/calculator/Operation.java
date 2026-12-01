package calculator;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Операції калькулятора.
 * Lombok: @RequiredArgsConstructor — конструктор для final-полів, @Getter — гетери.
 */
@Getter
@RequiredArgsConstructor
public enum Operation {
    ADD("+", "додавання", 2),
    SUBTRACT("-", "віднімання", 2),
    MULTIPLY("*", "множення", 2),
    DIVIDE("/", "ділення", 2),
    POWER("^", "піднесення до степеня", 2),
    SQRT("sqrt", "квадратний корінь", 1);

    private final String symbol;
    private final String title;
    private final int operandCount; // скільки чисел потрібно операції

    /**
     * Знаходить операцію за символом. Окрім основних, приймає звичні альтернативи:
     * x або × для множення, : або ÷ для ділення, √ для кореня.
     */
    public static Operation fromSymbol(String input) throws InvalidInputException {
        if (input == null || input.isBlank()) {
            throw new InvalidInputException("Операцію не введено");
        }
        String s = input.trim().toLowerCase();
        switch (s) {
            case "x": case "х": case "×": return MULTIPLY;   // латинська і кирилична «х»
            case ":": case "÷": return DIVIDE;
            case "√": case "корінь": return SQRT;
            default: break;
        }
        for (Operation operation : values()) {
            if (operation.symbol.equals(s)) {
                return operation;
            }
        }
        throw new InvalidInputException("Невідома операція: \"" + input.trim() + "\"");
    }

    public boolean isUnary() {
        return operandCount == 1;
    }

    /**
     * Виконує операцію. Для унарної операції (корінь) другий аргумент ігнорується.
     */
    public double apply(double a, double b) throws InvalidInputException {
        switch (this) {
            case ADD:      return Calculator.add(a, b);
            case SUBTRACT: return Calculator.subtract(a, b);
            case MULTIPLY: return Calculator.multiply(a, b);
            case DIVIDE:   return Calculator.divide(a, b);
            case POWER:    return Calculator.power(a, b);
            case SQRT:     return Calculator.sqrt(a);
            default:       throw new IllegalStateException("Операцію не реалізовано: " + this);
        }
    }

    // Рядок для меню: "+ (додавання), - (віднімання), ..."
    public static String help() {
        StringBuilder sb = new StringBuilder();
        for (Operation operation : values()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(operation.symbol).append(" (").append(operation.title).append(")");
        }
        return sb.toString();
    }
}
