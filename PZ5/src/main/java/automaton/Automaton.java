package automaton;

import java.util.ArrayList;
import java.util.List;

/**
 * Загальна логіка скінченного автомата: почати зі стану S, брати з рядка по одному символу
 * і переходити в новий стан за функцією переходів. Коли символи закінчились — повернути стан.
 *
 * Конкретні автомати відрізняються лише функцією переходів {@link #next(State, char)}.
 */
public abstract class Automaton {

    public static final State START = State.S;

    /**
     * Функція переходів: (поточний стан, прочитаний символ) -> новий стан.
     */
    protected abstract State next(State current, char symbol);

    /**
     * Обробляє весь рядок і повертає кінцевий стан.
     * Стан F поглинаючий («*» на діаграмі): з нього автомат уже не виходить,
     * тож дочитувати рядок після F немає сенсу — виходимо раніше.
     *
     * @throws IllegalArgumentException якщо input == null
     */
    public State run(String input) {
        requireInput(input);
        State state = START;
        for (int i = 0; i < input.length() && state != State.F; i++) {
            state = next(state, input.charAt(i));
        }
        return state;
    }

    /**
     * Те саме, але повертає всю послідовність станів (для налагодження і демонстрації).
     * Перший елемент — початковий стан S, далі по одному стану на кожен прочитаний символ.
     */
    public List<State> trace(String input) {
        requireInput(input);
        List<State> states = new ArrayList<>();
        State state = START;
        states.add(state);
        for (int i = 0; i < input.length(); i++) {
            state = next(state, input.charAt(i));
            states.add(state);
        }
        return states;
    }

    // Чи є в рядку слово TEST — «так», якщо автомат закінчив у стані F
    public boolean accepts(String input) {
        return run(input) == State.F;
    }

    private static void requireInput(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Вхідний рядок не може бути null");
        }
    }
}
