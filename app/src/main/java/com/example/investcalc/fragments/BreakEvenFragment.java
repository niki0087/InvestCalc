package com.example.investcalc.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;
import com.example.investcalc.R;
import java.text.DecimalFormat;

public class BreakEvenFragment extends Fragment {

    private EditText quantityInput, priceInput, commissionInput;
    private Button calculateBtn;
    private TextView resultText;
    private DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
    private DecimalFormat percentFormat = new DecimalFormat("0.00");

    public BreakEvenFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_break_even, container, false);

        initializeViews(view);
        setupButtonListeners();

        return view;
    }

    private void initializeViews(View view) {
        quantityInput = view.findViewById(R.id.quantityInput);
        priceInput = view.findViewById(R.id.priceInput);
        commissionInput = view.findViewById(R.id.commissionInput);
        calculateBtn = view.findViewById(R.id.calculateBtn);
        resultText = view.findViewById(R.id.resultText);

        // Устанавливаем значения по умолчанию
        quantityInput.setText("100");
        priceInput.setText("150.0");
        commissionInput.setText("0.3");
    }

    private void setupButtonListeners() {
        calculateBtn.setOnClickListener(v -> calculateBreakEven());
    }

    private void calculateBreakEven() {
        try {
            int quantity = Integer.parseInt(quantityInput.getText().toString());
            double price = Double.parseDouble(priceInput.getText().toString());
            double commission = Double.parseDouble(commissionInput.getText().toString());

            if (quantity <= 0 || price <= 0) {
                showError("Введите корректные значения");
                return;
            }

            double commissionRate = commission / 100.0;
            double totalPurchaseCost = (quantity * price) * (1 + commissionRate);
            double breakEvenTotal = totalPurchaseCost / (1 - commissionRate);
            double breakEvenPerShare = breakEvenTotal / quantity;
            double growthBreakEven = ((breakEvenPerShare / price) - 1) * 100.0;

            String result = String.format(
                "Общие затраты: %s руб.\n\n" +
                "Цена безубыточности: %s руб.\n" +
                "Минимальный рост: +%s%%",
                decimalFormat.format(totalPurchaseCost),
                percentFormat.format(breakEvenPerShare),
                percentFormat.format(growthBreakEven)
            );

            resultText.setText(result);

        } catch (NumberFormatException e) {
            showError("Проверьте правильность введенных чисел");
        }
    }

    private void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
    }
}
