package automaton;

/**
 * Виправлений автомат пошуку слова "TEST" (завдання 3*).
 *
 * Що не так на діаграмі: переходи «невдачі» (!E, !S, !T) завжди ведуть у S.
 * Але якщо символ, на якому сталася невдача, — 'T', то він сам починає нове входження TEST,
 * і правильний наступний стан — 1, а не S.
 *
 * Виправлені переходи (решта — як на діаграмі):
 *   1 --T--> 1   ("TT":   останнє T може бути початком TEST)
 *   2 --T--> 1   ("TET":  останнє T може бути початком TEST)
 *   3 --T--> F   (як і було; для 3 інших виправлень не потрібно:
 *                 будь-який символ, крім T, після "TES" не починає нового входження)
 *
 * Загальне правило (як у алгоритмі Кнута—Морріса—Пратта): після кожного символу автомат
 * перебуває у стані k, де k — довжина найдовшого кінця прочитаного рядка, що збігається з початком "TEST".
 *
 * Регістр має значення: "test" — не TEST. Шукаються латинські літери:
 * кирилична "Т" виглядає так само, але це інший символ.
 */
public class TestWordAutomaton extends Automaton {

    @Override
    protected State next(State current, char symbol) {
        switch (current) {
            case S:
                return symbol == 'T' ? State.Q1 : State.S;
            case Q1:
                if (symbol == 'E') {
                    return State.Q2;
                }
                return symbol == 'T' ? State.Q1 : State.S;    // виправлення: було завжди S
            case Q2:
                if (symbol == 'S') {
                    return State.Q3;
                }
                return symbol == 'T' ? State.Q1 : State.S;    // виправлення: було завжди S
            case Q3:
                return symbol == 'T' ? State.F : State.S;
            case F:
                return State.F;
            default:
                throw new IllegalStateException("Невідомий стан: " + current);
        }
    }
}
