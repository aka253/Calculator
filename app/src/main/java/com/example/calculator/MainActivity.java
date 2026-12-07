package com.example.calculator;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private CalculatorEngine engine;

    private TextView tvExpression;
    private TextView tvResult;
    private LinearLayout historyPanel;
    private View vHistoryDimOverlay;
    private ListView listViewHistory;
    private TextView tvEmptyHistory;
    private LinearLayout displayLayout;
    private LinearLayout memoryBar;
    private ImageButton btnClearHistory;

    private Button btnMc, btnMr, btnMv;
    private boolean isHistoryVisible = false;
    private HistoryAdapter historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        engine = new CalculatorEngine();
        initViews();
        setupClickListeners();
        updateDisplay();
    }

    private void initViews() {
        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        historyPanel = findViewById(R.id.historyPanel);
        vHistoryDimOverlay = findViewById(R.id.vHistoryDimOverlay);
        listViewHistory = findViewById(R.id.listViewHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        displayLayout = findViewById(R.id.displayLayout);
        memoryBar = findViewById(R.id.memoryBar);
        btnClearHistory = findViewById(R.id.btnClearHistory);

        btnMc = findViewById(R.id.btnMc);
        btnMr = findViewById(R.id.btnMr);
        btnMv = findViewById(R.id.btnMv);

        historyAdapter = new HistoryAdapter();
        listViewHistory.setAdapter(historyAdapter);

        listViewHistory.setOnItemClickListener((parent, view, position, id) -> toggleHistory());
    }

    private class HistoryAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return engine.getHistoryList().size();
        }

        @Override
        public CalculatorEngine.HistoryItem getItem(int position) {
            return engine.getHistoryList().get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
            }
            CalculatorEngine.HistoryItem item = getItem(position);
            TextView tvExpr = convertView.findViewById(R.id.tvHistoryExpr);
            TextView tvRes = convertView.findViewById(R.id.tvHistoryRes);
            tvExpr.setText(item.getExpression());
            tvRes.setText(item.getResult());
            return convertView;
        }
    }

    private void setupClickListeners() {
        // Digits
        setDigitClickListener(R.id.btn0, "0");
        setDigitClickListener(R.id.btn1, "1");
        setDigitClickListener(R.id.btn2, "2");
        setDigitClickListener(R.id.btn3, "3");
        setDigitClickListener(R.id.btn4, "4");
        setDigitClickListener(R.id.btn5, "5");
        setDigitClickListener(R.id.btn6, "6");
        setDigitClickListener(R.id.btn7, "7");
        setDigitClickListener(R.id.btn8, "8");
        setDigitClickListener(R.id.btn9, "9");

        // Decimal & Sign
        findViewById(R.id.btnDecimal).setOnClickListener(v -> {
            engine.inputDecimal();
            updateDisplay();
        });

        findViewById(R.id.btnSign).setOnClickListener(v -> {
            engine.toggleSign();
            updateDisplay();
        });

        // Operators
        setOperatorClickListener(R.id.btnAdd, "+");
        setOperatorClickListener(R.id.btnSubtract, "-");
        setOperatorClickListener(R.id.btnMultiply, "×");
        setOperatorClickListener(R.id.btnDivide, "÷");

        // Equals
        findViewById(R.id.btnEquals).setOnClickListener(v -> {
            engine.calculateEquals();
            updateDisplay();
            updateMemoryButtons();
        });

        // Advanced Operations
        findViewById(R.id.btnSquare).setOnClickListener(v -> {
            engine.applySquare();
            updateDisplay();
            updateMemoryButtons();
        });

        findViewById(R.id.btnSqrt).setOnClickListener(v -> {
            engine.applySquareRoot();
            updateDisplay();
            updateMemoryButtons();
        });

        findViewById(R.id.btnReciprocal).setOnClickListener(v -> {
            engine.applyReciprocal();
            updateDisplay();
            updateMemoryButtons();
        });

        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            engine.applyPercentage();
            updateDisplay();
        });

        // Auxiliary Operations
        findViewById(R.id.btnCe).setOnClickListener(v -> {
            engine.clearEntry();
            updateDisplay();
        });

        findViewById(R.id.btnC).setOnClickListener(v -> {
            engine.allClear();
            updateDisplay();
            updateMemoryButtons();
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            engine.backspace();
            updateDisplay();
        });

        // Memory Operations
        findViewById(R.id.btnMc).setOnClickListener(v -> {
            engine.memoryClear();
            updateMemoryButtons();
        });

        findViewById(R.id.btnMr).setOnClickListener(v -> {
            engine.memoryRecall();
            updateDisplay();
        });

        findViewById(R.id.btnMPlus).setOnClickListener(v -> {
            engine.memoryAdd();
            updateMemoryButtons();
        });

        findViewById(R.id.btnMMinus).setOnClickListener(v -> {
            engine.memorySubtract();
            updateMemoryButtons();
        });

        findViewById(R.id.btnMs).setOnClickListener(v -> {
            engine.memoryStore();
            updateMemoryButtons();
        });

        // History Toggle & Clear
        findViewById(R.id.btnHistory).setOnClickListener(v -> toggleHistory());

        btnClearHistory.setOnClickListener(v -> {
            engine.clearHistory();
            refreshHistoryList();
        });
    }

    private void setDigitClickListener(int viewId, String digit) {
        findViewById(viewId).setOnClickListener(v -> {
            engine.inputDigit(digit);
            updateDisplay();
        });
    }

    private void setOperatorClickListener(int viewId, String operator) {
        findViewById(viewId).setOnClickListener(v -> {
            engine.setOperator(operator);
            updateDisplay();
        });
    }

    private void updateDisplay() {
        tvExpression.setText(engine.getExpression());
        tvResult.setText(engine.getCurrentInput());
    }

    private void updateMemoryButtons() {
        boolean hasMem = engine.hasMemory();
        btnMc.setEnabled(hasMem);
        btnMr.setEnabled(hasMem);
        btnMv.setEnabled(hasMem);
    }

    private void toggleHistory() {
        isHistoryVisible = !isHistoryVisible;
        if (isHistoryVisible) {
            refreshHistoryList();
            historyPanel.setVisibility(View.VISIBLE);
            vHistoryDimOverlay.setVisibility(View.VISIBLE);
            displayLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.current_calc_dark_bg));
            memoryBar.setBackgroundColor(ContextCompat.getColor(this, R.color.current_calc_dark_bg));
        } else {
            historyPanel.setVisibility(View.GONE);
            vHistoryDimOverlay.setVisibility(View.GONE);
            displayLayout.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            memoryBar.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        }
    }

    private void refreshHistoryList() {
        historyAdapter.notifyDataSetChanged();
        List<CalculatorEngine.HistoryItem> history = engine.getHistoryList();
        if (history.isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            listViewHistory.setVisibility(View.GONE);
        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            listViewHistory.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        engine.saveState(outState);
        outState.putBoolean("isHistoryVisible", isHistoryVisible);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        engine.restoreState(savedInstanceState);
        isHistoryVisible = savedInstanceState.getBoolean("isHistoryVisible", false);
        if (isHistoryVisible) {
            historyPanel.setVisibility(View.VISIBLE);
            vHistoryDimOverlay.setVisibility(View.VISIBLE);
            displayLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.current_calc_dark_bg));
            memoryBar.setBackgroundColor(ContextCompat.getColor(this, R.color.current_calc_dark_bg));
            refreshHistoryList();
        }
        updateDisplay();
        updateMemoryButtons();
    }
}
