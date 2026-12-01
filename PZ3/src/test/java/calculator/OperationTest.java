package calculator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OperationTest {

    @Test
    void testFromSymbol() throws InvalidInputException {
        Assertions.assertEquals(Operation.ADD, Operation.fromSymbol("+"));
        Assertions.assertEquals(Operation.SUBTRACT, Operation.fromSymbol(" - "));
        Assertions.assertEquals(Operation.MULTIPLY, Operation.fromSymbol("*"));
        Assertions.assertEquals(Operation.MULTIPLY, Operation.fromSymbol("x"));
        Assertions.assertEquals(Operation.DIVIDE, Operation.fromSymbol("/"));
        Assertions.assertEquals(Operation.DIVIDE, Operation.fromSymbol(":"));
        Assertions.assertEquals(Operation.POWER, Operation.fromSymbol("^"));
        Assertions.assertEquals(Operation.SQRT, Operation.fromSymbol("SQRT"));
    }

    @Test
    void testUnknownOperationThrowsInvalidInputException() {
        Assertions.assertThrows(InvalidInputException.class, () -> Operation.fromSymbol("%"));
        Assertions.assertThrows(InvalidInputException.class, () -> Operation.fromSymbol("плюс"));
        Assertions.assertThrows(InvalidInputException.class, () -> Operation.fromSymbol(""));
        Assertions.assertThrows(InvalidInputException.class, () -> Operation.fromSymbol(null));
    }

    @Test
    void testApplyDelegatesToCalculator() throws InvalidInputException {
        Assertions.assertEquals(12.0, Operation.MULTIPLY.apply(3, 4), 0);
        Assertions.assertEquals(4.0, Operation.SQRT.apply(16, 999), 0, "Другий аргумент кореня ігнорується");
        Assertions.assertThrows(ArithmeticException.class, () -> Operation.DIVIDE.apply(1, 0));
        Assertions.assertThrows(InvalidInputException.class, () -> Operation.SQRT.apply(-1, 0));
    }

    @Test
    void testOperandCount() {
        Assertions.assertTrue(Operation.SQRT.isUnary());
        Assertions.assertTrue(!Operation.ADD.isUnary());
        Assertions.assertEquals(2, Operation.DIVIDE.getOperandCount());
    }
}
