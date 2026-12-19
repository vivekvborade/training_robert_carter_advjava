import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculatorTest {
    private Calculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new Calculator();
    }

    @Test
    @DisplayName("Add two numbers")
    void addNumbers() {
        assertEquals(5, calculator.add(2, 3));
    }

    @Test
    @DisplayName("Subtract two numbers")
    void subtractNumbers() {
        assertEquals(-1, calculator.subtract(2, 3));
    }

    @Test
    @DisplayName("Divide two numbers")
    void divideNumbers() {
        assertEquals(4, calculator.divide(8, 2));
    }

    @Test
    @DisplayName("Dividing by zero throws ArithmeticException")
    void divideByZero() {
        assertThrows(ArithmeticException.class, () -> calculator.divide(8, 0));
    }
}
