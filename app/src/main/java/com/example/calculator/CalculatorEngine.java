package com.example.calculator;

import android.os.Bundle;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class CalculatorEngine {

    public static class HistoryItem {
        private final String expression;
        private final String result;

        public HistoryItem(String expression, String result) {
            this.expression = expression;
            this.result = result;
        }

        public String getExpression() {
            return expression;
        }

        public String getResult() {
            return result;
        }
    }

    private String currentInput = "0";
    private String expression = "";
    private BigDecimal operand1 = null;
    private String pendingOperator = null;
    private boolean isNewNumber = true;
    private boolean isError = false;

    private BigDecimal memory = BigDecimal.ZERO;
    private boolean hasMemory = false;

    private final List<HistoryItem> historyList = new ArrayList<>();

    public String getCurrentInput() {
        return currentInput;
    }

    public String getExpression() {
        return expression;
    }

    public boolean hasMemory() {
        return hasMemory;
    }

    public List<HistoryItem> getHistoryList() {
        return historyList;
    }

    public void clearHistory() {
        historyList.clear();
    }

    public void inputDigit(String digit) {
        if (isError) {
            allClear();
        }
        if (isNewNumber) {
            currentInput = digit;
            isNewNumber = false;
        } else {
            if (currentInput.equals("0")) {
                currentInput = digit;
            } else {
                currentInput += digit;
            }
        }
    }

    public void inputDecimal() {
        if (isError) {
            allClear();
        }
        if (isNewNumber) {
            currentInput = "0.";
            isNewNumber = false;
        } else if (!currentInput.contains(".")) {
            currentInput += ".";
        }
    }

    public void clearEntry() {
        if (isError) {
            allClear();
        } else {
            currentInput = "0";
            isNewNumber = true;
        }
    }

    public void allClear() {
        currentInput = "0";
        expression = "";
        operand1 = null;
        pendingOperator = null;
        isNewNumber = true;
        isError = false;
    }

    public void backspace() {
        if (isError || isNewNumber) return;
        if (currentInput.length() > 1) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if (currentInput.equals("-") || currentInput.isEmpty()) {
                currentInput = "0";
                isNewNumber = true;
            }
        } else {
            currentInput = "0";
            isNewNumber = true;
        }
    }

    public void toggleSign() {
        if (isError) return;
        if (currentInput.equals("0")) return;
        if (currentInput.startsWith("-")) {
            currentInput = currentInput.substring(1);
        } else {
            currentInput = "-" + currentInput;
        }
    }

    public void setOperator(String operator) {
        if (isError) {
            allClear();
        }
        BigDecimal currentVal = parseCurrentInput();

        if (operand1 != null && pendingOperator != null && !isNewNumber) {
            operand1 = calculate(operand1, currentVal, pendingOperator);
            currentInput = formatNumber(operand1);
        } else {
            operand1 = currentVal;
        }

        pendingOperator = operator;
        expression = formatNumber(operand1) + " " + operator;
        isNewNumber = true;
    }

    public void calculateEquals() {
        if (isError || operand1 == null || pendingOperator == null) return;
        BigDecimal operand2 = parseCurrentInput();
        String exprFull = expression + " " + formatNumber(operand2) + " =";
        BigDecimal result = calculate(operand1, operand2, pendingOperator);

        if (isError) {
            currentInput = "Cannot divide by zero";
            expression = "";
        } else {
            currentInput = formatNumber(result);
            expression = exprFull; // Keep full equation above result (e.g. "12 + 8 =")
            historyList.add(0, new HistoryItem(exprFull, currentInput));
            operand1 = result;
        }
        pendingOperator = null;
        isNewNumber = true;
    }

    public void applySquareRoot() {
        if (isError) {
            allClear();
        }
        BigDecimal val = parseCurrentInput();
        if (val.compareTo(BigDecimal.ZERO) < 0) {
            isError = true;
            currentInput = "Invalid input";
            expression = "";
            return;
        }
        String expr = "√(" + formatNumber(val) + ") =";
        BigDecimal result = sqrt(val, 10);
        currentInput = formatNumber(result);
        expression = expr;
        historyList.add(0, new HistoryItem(expr, currentInput));
        isNewNumber = true;
    }

    public void applySquare() {
        if (isError) {
            allClear();
        }
        BigDecimal val = parseCurrentInput();
        String expr = "sqr(" + formatNumber(val) + ") =";
        BigDecimal result = val.multiply(val);
        currentInput = formatNumber(result);
        expression = expr;
        historyList.add(0, new HistoryItem(expr, currentInput));
        isNewNumber = true;
    }

    public void applyReciprocal() {
        if (isError) {
            allClear();
        }
        BigDecimal val = parseCurrentInput();
        if (val.compareTo(BigDecimal.ZERO) == 0) {
            isError = true;
            currentInput = "Cannot divide by zero";
            expression = "";
            return;
        }
        String expr = "1/(" + formatNumber(val) + ") =";
        BigDecimal result = BigDecimal.ONE.divide(val, 10, RoundingMode.HALF_UP);
        currentInput = formatNumber(result);
        expression = expr;
        historyList.add(0, new HistoryItem(expr, currentInput));
        isNewNumber = true;
    }

    public void applyPercentage() {
        if (isError) {
            allClear();
        }
        BigDecimal val = parseCurrentInput();
        if (operand1 != null && (pendingOperator != null && (pendingOperator.equals("+") || pendingOperator.equals("-")))) {
            BigDecimal pct = operand1.multiply(val).divide(new BigDecimal(100), 10, RoundingMode.HALF_UP);
            currentInput = formatNumber(pct);
        } else {
            BigDecimal result = val.divide(new BigDecimal(100), 10, RoundingMode.HALF_UP);
            currentInput = formatNumber(result);
        }
        isNewNumber = true;
    }

    // State preservation methods
    public void saveState(Bundle outState) {
        outState.putString("currentInput", currentInput);
        outState.putString("expression", expression);
        outState.putSerializable("operand1", operand1);
        outState.putString("pendingOperator", pendingOperator);
        outState.putBoolean("isNewNumber", isNewNumber);
        outState.putBoolean("isError", isError);
        outState.putSerializable("memory", memory);
        outState.putBoolean("hasMemory", hasMemory);

        ArrayList<String> historyExprs = new ArrayList<>();
        ArrayList<String> historyRes = new ArrayList<>();
        for (HistoryItem item : historyList) {
            historyExprs.add(item.getExpression());
            historyRes.add(item.getResult());
        }
        outState.putStringArrayList("historyExprs", historyExprs);
        outState.putStringArrayList("historyRes", historyRes);
    }

    public void restoreState(Bundle savedState) {
        if (savedState == null) return;
        currentInput = savedState.getString("currentInput", "0");
        expression = savedState.getString("expression", "");
        operand1 = (BigDecimal) savedState.getSerializable("operand1");
        pendingOperator = savedState.getString("pendingOperator");
        isNewNumber = savedState.getBoolean("isNewNumber", true);
        isError = savedState.getBoolean("isError", false);
        memory = (BigDecimal) savedState.getSerializable("memory");
        if (memory == null) memory = BigDecimal.ZERO;
        hasMemory = savedState.getBoolean("hasMemory", false);

        historyList.clear();
        ArrayList<String> historyExprs = savedState.getStringArrayList("historyExprs");
        ArrayList<String> historyRes = savedState.getStringArrayList("historyRes");
        if (historyExprs != null && historyRes != null && historyExprs.size() == historyRes.size()) {
            for (int i = 0; i < historyExprs.size(); i++) {
                historyList.add(new HistoryItem(historyExprs.get(i), historyRes.get(i)));
            }
        }
    }

    // Memory operations
    public void memoryClear() {
        memory = BigDecimal.ZERO;
        hasMemory = false;
    }

    public void memoryRecall() {
        if (hasMemory) {
            currentInput = formatNumber(memory);
            isNewNumber = true;
        }
    }

    public void memoryAdd() {
        memory = memory.add(parseCurrentInput());
        hasMemory = true;
        isNewNumber = true;
    }

    public void memorySubtract() {
        memory = memory.subtract(parseCurrentInput());
        hasMemory = true;
        isNewNumber = true;
    }

    public void memoryStore() {
        memory = parseCurrentInput();
        hasMemory = true;
        isNewNumber = true;
    }

    private BigDecimal parseCurrentInput() {
        try {
            return new BigDecimal(currentInput);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal calculate(BigDecimal a, BigDecimal b, String op) {
        switch (op) {
            case "+":
                return a.add(b);
            case "-":
                return a.subtract(b);
            case "×":
            case "*":
                return a.multiply(b);
            case "÷":
            case "/":
                if (b.compareTo(BigDecimal.ZERO) == 0) {
                    isError = true;
                    return BigDecimal.ZERO;
                }
                return a.divide(b, 10, RoundingMode.HALF_UP);
            default:
                return b;
        }
    }

    private String formatNumber(BigDecimal bd) {
        bd = bd.stripTrailingZeros();
        return bd.toPlainString();
    }

    private BigDecimal sqrt(BigDecimal value, int scale) {
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal two = new BigDecimal(2);
        BigDecimal x0 = new BigDecimal(Math.sqrt(value.doubleValue()));
        BigDecimal x1 = value.divide(two, scale, RoundingMode.HALF_UP);
        while (x1.subtract(x0).abs().compareTo(new BigDecimal("1E-" + scale)) > 0) {
            x0 = x1;
            x1 = value.divide(x0, scale, RoundingMode.HALF_UP).add(x0).divide(two, scale, RoundingMode.HALF_UP);
        }
        return x1.stripTrailingZeros();
    }
}
