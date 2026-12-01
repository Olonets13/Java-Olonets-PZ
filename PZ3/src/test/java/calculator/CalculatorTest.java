package calculator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

class CalculatorTest {

    private static final double DELTA = 1e-9;

    // ---------- Звичайні обчислення ----------

    @Test
    void testBasicOperations() throws InvalidInputException {
        Assertions.assertEquals(5.0, Calculator.add(2, 3), DELTA);
        Assertions.assertEquals(-1.0, Calculator.subtract(2, 3), DELTA);
        Assertions.assertEquals(6.0, Calculator.multiply(2, 3), DELTA);
        Assertions.assertEquals(2.5, Calculator.divide(5, 2), DELTA);
        Assertions.assertEquals(0.3, Calculator.add(0.1, 0.2), DELTA);
    }

    @Test
    void testSqrtAndPower() throws InvalidInputException {
        Assertions.assertEquals(3.0, Calculator.sqrt(9), DELTA);
        Assertions.assertEquals(0.0, Calculator.sqrt(0), DELTA);
        Assertions.assertEquals(1024.0, Calculator.power(2, 10), DELTA);
        Assertions.assertEquals(0.25, Calculator.power(2, -2), DELTA);
        Assertions.assertEquals(-8.0, Calculator.power(-2, 3), DELTA);
    }

    // ---------- Ділення на нуль ----------

    @Test
    void testDivisionByZeroThrowsArithmeticException() {
        ArithmeticException e = Assertions.assertThrows(ArithmeticException.class,
                () -> Calculator.divide(10, 0));
        Assertions.assertEquals("Ділення на нуль неможливе", e.getMessage());
    }

    @Test
    void testDivisionByNegativeZeroAndZeroByZero() {
        Assertions.assertThrows(ArithmeticException.class, () -> Calculator.divide(10, -0.0));
        Assertions.assertThrows(ArithmeticException.class, () -> Calculator.divide(0, 0));
    }

    @Test
    void testZeroToNegativePowerIsDivisionByZero() {
        Assertions.assertThrows(ArithmeticException.class, () -> Calculator.power(0, -1));
    }

    @Test
    void testOverflowThrowsArithmeticException() {
        Assertions.assertThrows(ArithmeticException.class, () -> Calculator.multiply(Double.MAX_VALUE, 2));
        Assertions.assertThrows(ArithmeticException.class, () -> Calculator.add(Double.MAX_VALUE, Double.MAX_VALUE));
    }

    // ---------- Власне виключення InvalidInputException ----------

    @Test
    void testSqrtOfNegativeNumberThrowsInvalidInputException() {
        InvalidInputException e = Assertions.assertThrows(InvalidInputException.class,
                () -> Calculator.sqrt(-4));
        Assertions.assertTrue(e.getMessage().contains("від'ємного"), e.getMessage());
    }

    @Test
    void testNegativeBaseWithFractionalExponentThrowsInvalidInputException() {
        Assertions.assertThrows(InvalidInputException.class, () -> Calculator.power(-8, 0.5));
    }

    @Test
    void testNaNAndInfinityAreRejectedByEveryMethod() {
        double nan = Double.NaN;
        double inf = Double.POSITIVE_INFINITY;
        Assertions.assertThrows(InvalidInputException.class, () -> Calculator.add(nan, 1));
        Assertions.assertThrows(InvalidInputException.class, () -> Calculator.subtract(1, inf));
        Assertions.assertThrows(InvalidInputException.class, () -> Calculator.multiply(inf, 1));
        Assertions.assertThrows(InvalidInputException.class, () -> Calculator.divide(1, nan));
        Assertions.assertThrows(InvalidInputException.class, () -> Calculator.sqrt(nan));
        Assertions.assertThrows(InvalidInputException.class, () -> Calculator.power(inf, 2));
    }

    @Test
    void testInvalidInputExceptionIsChecked() {
        // Власне виключення — перевіряєме: його не можна «забути» обробити
        Assertions.assertTrue(Exception.class.isAssignableFrom(InvalidInputException.class));
        Assertions.assertTrue(!RuntimeException.class.isAssignableFrom(InvalidInputException.class));
    }

    // ---------- Структура класу ----------

    @Test
    void testCalculatorCannotBeInstantiated() throws NoSuchMethodException {
        Assertions.assertTrue(Modifier.isAbstract(Calculator.class.getModifiers()), "Клас має бути абстрактним");
        Assertions.assertTrue(Modifier.isPrivate(Calculator.class.getDeclaredConstructor().getModifiers()),
                "Конструктор має бути приватним");
    }
}
