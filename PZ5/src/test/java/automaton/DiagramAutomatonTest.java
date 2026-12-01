package automaton;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Тести автомата, реалізованого точно за діаграмою.
 * Показують, що він правильно працює на звичайних рядках, але має помилку (завдання 3*).
 */
class DiagramAutomatonTest {

    private final Automaton diagram = new DiagramAutomaton();
    private final Automaton fixed = new TestWordAutomaton();

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({
            "abcTESTabc, F",
            "abcTES,     3",
            "'',         S",
            "T,          1",
            "TE,         2",
            "TX,         S",
            "TEX,        S",
            "TESX,       S",
            "TESTxyz,    F"
    })
    void worksOnOrdinaryStrings(String input, String expected) {
        Assertions.assertEquals(expected, diagram.run(input).getLabel());
    }

    /**
     * Знайдені помилки: у кожному з цих рядків є "TEST", але автомат з діаграми не доходить до F.
     * Причина: на переходах !E (зі стану 1) і !S (зі стану 2) символ 'T' губиться,
     * хоча він міг бути початком нового входження слова.
     */
    @ParameterizedTest(name = "\"{0}\": діаграма -> {1}, виправлений -> F")
    @CsvSource({
            "TTEST,    1",   // S -T-> 1 -T-> S -E-> S -S-> S -T-> 1
            "TETEST,   1",   // S -T-> 1 -E-> 2 -T-> S -E-> S -S-> S -T-> 1
            "xTTESTx,  S",
            "TTESTT,   S",
            "TETESTx,  S"
    })
    void diagramMissesWordAfterRepeatedT(String input, String diagramResult) {
        Assertions.assertEquals(diagramResult, diagram.run(input).getLabel(), "Помилка діаграми відтворюється");
        Assertions.assertEquals(State.F, fixed.run(input), "Виправлений автомат знаходить TEST");
    }

    /**
     * Пошук помилок перебором: усі рядки до довжини 6 з літер T, E, S, X,
     * для яких діаграма і виправлений автомат дають різний результат щодо наявності TEST.
     */
    @Test
    void bruteForceFindsShortestCounterexample() {
        List<String> counterexamples = java.util.stream.IntStream.rangeClosed(0, 6)
                .boxed()
                .flatMap(length -> TestWordAutomatonTest.allStrings(length).stream())
                .filter(input -> input.contains("TEST") && !diagram.accepts(input))
                .collect(Collectors.toList());

        Assertions.assertEquals("TTEST", counterexamples.get(0), "Найкоротший рядок, на якому помиляється діаграма");
        Assertions.assertTrue(counterexamples.contains("TETEST"), counterexamples.toString());
        Assertions.assertTrue(counterexamples.stream().allMatch(fixed::accepts), "Виправлений автомат приймає всі");
    }

    @Test
    void diagramNeverGivesFalsePositive() {
        // Помилка діаграми лише в один бік: вона може пропустити TEST, але не «знайти» його там, де його немає
        for (int length = 0; length <= 7; length++) {
            for (String input : TestWordAutomatonTest.allStrings(length)) {
                if (diagram.accepts(input)) {
                    Assertions.assertTrue(input.contains("TEST"), input);
                }
            }
        }
    }
}
