package calculator;

import lombok.experimental.StandardException;

/**
 * Власне виключення: некоректні вхідні дані
 * (від'ємне число під коренем, текст замість числа, невідома операція тощо).
 *
 * Перевіряєме (extends Exception), тому компілятор змушує
 * або обробити його в try-catch, або явно оголосити throws.
 *
 * Lombok @StandardException генерує чотири стандартні конструктори:
 *   InvalidInputException()
 *   InvalidInputException(String message)
 *   InvalidInputException(Throwable cause)
 *   InvalidInputException(String message, Throwable cause)
 */
@StandardException
public class InvalidInputException extends Exception {
    private static final long serialVersionUID = 1L; // виключення серіалізовані, тому версію задаємо явно
}
