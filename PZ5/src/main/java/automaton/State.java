package automaton;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Стани автомата з діаграми.
 * Число в назві стану — скільки перших літер слова "TEST" уже знайдено підряд.
 */
@Getter
@RequiredArgsConstructor
public enum State {
    S("S", "початковий: нічого не знайдено"),
    Q1("1", "знайдено \"T\""),
    Q2("2", "знайдено \"TE\""),
    Q3("3", "знайдено \"TES\""),
    F("F", "знайдено \"TEST\" (кінцевий, поглинаючий)");

    private final String label;        // як стан підписаний на діаграмі
    private final String description;

    @Override
    public String toString() {
        return label;
    }
}
