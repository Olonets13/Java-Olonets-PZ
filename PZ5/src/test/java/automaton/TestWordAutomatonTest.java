package automaton;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.Stream;

/**
 * Тести виправленого автомата. Очікуваний стан записано так, як на діаграмі: S, 1, 2, 3, F.
 */
class TestWordAutomatonTest {

    private final Automaton automaton = new TestWordAutomaton();

    // ---------- Приклади з умови ----------

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({
            "abcTESTabc, F",
            "abcTES,     3"
    })
    void examplesFromTask(String input, String expected) {
        Assertions.assertEquals(expected, automaton.run(input).getLabel());
    }

    // ---------- Кожен перехід діаграми ----------

    @ParameterizedTest(name = "\"{0}\" -> {1}  ({2})")
    @CsvSource({
            "'',        S, порожній рядок — автомат залишається в S",
            "x,         S, S --!T--> S",
            "T,         1, S --T--> 1",
            "TE,        2, 1 --E--> 2",
            "TES,       3, 2 --S--> 3",
            "TEST,      F, 3 --T--> F",
            "TX,        S, 1 --!E--> S",
            "TEX,       S, 2 --!S--> S",
            "TESX,      S, 3 --!T--> S",
            "TESTxyz,   F, F --*--> F: після F будь-які символи",
            "TESTTEST,  F, F поглинаючий",
            "TEST!@#1 , F, F поглинаючий для будь-яких символів"
    })
    void everyTransitionOfDiagram(String input, String expected, String transition) {
        Assertions.assertEquals(expected, automaton.run(input).getLabel(), transition);
    }

    // ---------- Положення слова в рядку і проміжні стани ----------

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({
            "TEST,                F",   // рядок і є словом
            "xxxTEST,             F",   // слово в кінці
            "TESTxxx,             F",   // слово на початку
            "xxTESTxx,            F",   // слово в середині
            "aTESbTEST,           F",   // спершу неповне входження, потім повне
            "TESTEST,             F",   // накладання двох входжень
            "abcdefgh,            S",   // слова немає
            "TETSTE,              2",   // закінчується на TE
            "xxxT,                1",   // закінчується на T
            "TESxTES,             3",   // закінчується на TES
            "SETT,                1",
            "ESTTES,              3"
    })
    void positionsAndPartialMatches(String input, String expected) {
        Assertions.assertEquals(expected, automaton.run(input).getLabel());
    }

    // ---------- Схожі, але не ті символи ----------

    static Stream<Arguments> lookalikes() {
        return Stream.of(
                Arguments.of("test", "S", "малі літери"),
                Arguments.of("TeST", "1", "одна мала літера (останнє T — початок нового входження)"),
                Arguments.of("T E S T", "1", "пробіли між літерами"),
                Arguments.of("TES T", "1", "пробіл перед останньою T"),
                Arguments.of("ТEST", "1", "перша \"Т\" кирилична (U+0422), лише остання T латинська"),
                Arguments.of("ТESТ", "S", "обидві \"Т\" кириличні"),
                Arguments.of("TЕST", "1", "\"Е\" кирилична (U+0415)"),
                Arguments.of("TEST\n", "F", "перенесення рядка після слова"),
                Arguments.of("\tTEST", "F", "табуляція перед словом")
        );
    }

    @ParameterizedTest(name = "{2}: -> {1}")
    @MethodSource("lookalikes")
    void lookalikeCharactersAreNotTest(String input, String expected, String description) {
        Assertions.assertEquals(expected, automaton.run(input).getLabel(), description);
    }

    // ---------- Завдання 3*: рядки, на яких помилявся автомат з діаграми ----------

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({
            "TTEST,      F",   // 1 --T--> 1
            "TTTEST,     F",
            "TETEST,     F",   // 2 --T--> 1
            "TETETEST,   F",
            "xTTESTx,    F",
            "TESTTEST,   F",
            "TTE,        2",   // проміжні стани теж мають бути правильними
            "TETES,      3",
            "TET,        1",
            "TT,         1"
    })
    void fixedCasesWithRepeatedT(String input, String expected) {
        Assertions.assertEquals(expected, automaton.run(input).getLabel());
    }

    // ---------- Повний перебір ----------

    /**
     * Для КОЖНОГО рядка довжини n з літер T, E, S, X (X — «будь-який інший символ»)
     * автомат має дати той самий результат, що й еталон:
     *   F — якщо в рядку є "TEST";
     *   інакше k — довжина найдовшого кінця рядка, що збігається з початком "TEST".
     * Для n = 8 це 65 536 рядків.
     */
    @ParameterizedTest(name = "усі рядки довжини {0}")
    @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6, 7, 8})
    void matchesReferenceForAllStringsOfLength(int length) {
        for (String input : allStrings(length)) {
            Assertions.assertEquals(reference(input), automaton.run(input), "Рядок \"" + input + "\"");
        }
    }

    // ---------- Інше ----------

    @Test
    void traceShowsEveryState() {
        Assertions.assertEquals(List.of(State.S, State.Q1, State.Q2, State.Q3, State.F), automaton.trace("TEST"));
        Assertions.assertEquals(List.of(State.S, State.Q1, State.Q1, State.Q2), automaton.trace("TTE"));
        Assertions.assertEquals(List.of(State.S), automaton.trace(""));
    }

    @Test
    void acceptsMeansFinalStateF() {
        Assertions.assertTrue(automaton.accepts("abcTESTabc"));
        Assertions.assertTrue(!automaton.accepts("abcTES"));
    }

    @Test
    void longInputWithWordAtTheEnd() {
        String input = "x".repeat(100_000) + "TEST";
        Assertions.assertEquals(State.F, automaton.run(input));
    }

    @Test
    void nullInputIsRejected() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> automaton.run(null));
    }

    // ---------- Допоміжне ----------

    static List<String> allStrings(int length) {
        List<String> result = new java.util.ArrayList<>();
        char[] alphabet = {'T', 'E', 'S', 'X'};
        int total = (int) Math.pow(alphabet.length, length);
        for (int n = 0; n < total; n++) {
            char[] chars = new char[length];
            int value = n;
            for (int i = length - 1; i >= 0; i--) {
                chars[i] = alphabet[value % alphabet.length];
                value /= alphabet.length;
            }
            result.add(new String(chars));
        }
        return result;
    }

    // Еталон, написаний незалежно від автомата — прямо за визначенням
    static State reference(String input) {
        String word = "TEST";
        if (input.contains(word)) {
            return State.F;
        }
        for (int k = word.length() - 1; k > 0; k--) {
            if (input.endsWith(word.substring(0, k))) {
                return State.values()[k]; // S, Q1, Q2, Q3 — індекси 0..3
            }
        }
        return State.S;
    }
}
