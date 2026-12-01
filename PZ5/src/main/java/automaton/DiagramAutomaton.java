package automaton;

/**
 * Автомат ТОЧНО як на діаграмі із завдання (завдання 1).
 *
 *   S --T--> 1 --E--> 2 --S--> 3 --T--> F --*--> F
 *   S --!T-> S,  1 --!E-> S,  2 --!S-> S,  3 --!T-> S
 *
 * У ньому є помилка (завдання 3*): при невдачі автомат завжди повертається в S
 * і «забуває» поточний символ. А якщо цей символ — 'T', він сам може бути початком слова TEST.
 *
 *   "TTEST":  S -T-> 1 -T-> S -E-> S -S-> S -T-> 1   => 1, хоча TEST у рядку є
 *
 * Виправлена версія — {@link TestWordAutomaton}.
 * Цей клас залишено, щоб тести показували різницю між діаграмою і виправленням.
 */
public class DiagramAutomaton extends Automaton {

    @Override
    protected State next(State current, char symbol) {
        switch (current) {
            case S:
                return symbol == 'T' ? State.Q1 : State.S;
            case Q1:
                return symbol == 'E' ? State.Q2 : State.S;
            case Q2:
                return symbol == 'S' ? State.Q3 : State.S;
            case Q3:
                return symbol == 'T' ? State.F : State.S;
            case F:
                return State.F;
            default:
                throw new IllegalStateException("Невідомий стан: " + current);
        }
    }
}
