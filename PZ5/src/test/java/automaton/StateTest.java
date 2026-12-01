package automaton;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StateTest {

    @ParameterizedTest(name = "{0} підписаний як {1}")
    @CsvSource({"S, S", "Q1, 1", "Q2, 2", "Q3, 3", "F, F"})
    void labelsMatchDiagram(State state, String label) {
        Assertions.assertEquals(label, state.getLabel());
        Assertions.assertEquals(label, state.toString());
    }
}
