package com.example.calculator;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class CalculatorEngineTest {

    private CalculatorEngine engine;

    @Before
    public void setUp() {
        engine = new CalculatorEngine();
    }

    @Test
    public void testBasicAddition() {
        engine.inputDigit("5");
        engine.setOperator("+");
        engine.inputDigit("3");
        engine.calculateEquals();
        assertEquals("8", engine.getCurrentInput());
    }

    @Test
    public void testBasicSubtraction() {
        engine.inputDigit("1");
        engine.inputDigit("0");
        engine.setOperator("-");
        engine.inputDigit("4");
        engine.calculateEquals();
        assertEquals("6", engine.getCurrentInput());
    }

    @Test
    public void testDivisionByZero() {
        engine.inputDigit("5");
        engine.setOperator("÷");
        engine.inputDigit("0");
        engine.calculateEquals();
        assertEquals("Cannot divide by zero", engine.getCurrentInput());
    }

    @Test
    public void testSquareRoot() {
        engine.inputDigit("9");
        engine.applySquareRoot();
        assertEquals("3", engine.getCurrentInput());
    }

    @Test
    public void testSquare() {
        engine.inputDigit("4");
        engine.applySquare();
        assertEquals("16", engine.getCurrentInput());
    }

    @Test
    public void testReciprocal() {
        engine.inputDigit("4");
        engine.applyReciprocal();
        assertEquals("0.25", engine.getCurrentInput());
    }

    @Test
    public void testExpressionDisplayAfterEquals() {
        engine.inputDigit("1");
        engine.inputDigit("2");
        engine.setOperator("+");
        engine.inputDigit("8");
        engine.calculateEquals();

        assertEquals("20", engine.getCurrentInput());
        assertEquals("12 + 8 =", engine.getExpression());
    }

    @Test
    public void testMemoryOperations() {
        engine.inputDigit("5");
        engine.memoryStore();
        assertTrue(engine.hasMemory());

        engine.allClear();
        assertEquals("0", engine.getCurrentInput());

        engine.memoryRecall();
        assertEquals("5", engine.getCurrentInput());

        engine.memoryClear();
        assertFalse(engine.hasMemory());
    }

    @Test
    public void testHistoryStorage() {
        engine.inputDigit("1");
        engine.inputDigit("2");
        engine.setOperator("+");
        engine.inputDigit("8");
        engine.calculateEquals();

        assertEquals(1, engine.getHistoryList().size());
        assertEquals("12 + 8 =", engine.getHistoryList().get(0).getExpression());
        assertEquals("20", engine.getHistoryList().get(0).getResult());
    }

    @Test
    public void testErrorRecovery() {
        engine.inputDigit("5");
        engine.setOperator("÷");
        engine.inputDigit("0");
        engine.calculateEquals();
        assertEquals("Cannot divide by zero", engine.getCurrentInput());

        // Pressing digit should recover from error
        engine.inputDigit("2");
        assertEquals("2", engine.getCurrentInput());
    }
}
