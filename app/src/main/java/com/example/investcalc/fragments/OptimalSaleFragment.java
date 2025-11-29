package com.example.investcalc.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;
import com.example.investcalc.R;
import java.text.DecimalFormat;

public class OptimalSaleFragment extends Fragment {

    private EditText quantityInput, buyPriceInput, commissionInput, targetInput;
    private Spinner targetType;
    private Button calculateBtn;
    private TextView resultText;
    private DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
    private DecimalFormat percentFormat = new DecimalFormat("0.00");

    public OptimalSaleFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_optimal_sale, container, false);

        initializeViews(view);
        setupSpinner();
        setupButtonListeners();

        return view;
    }

    private void initializeViews(View view) {
        quantityInput = view.findViewById(R.id.quantityInput);
        buyPriceInput = view.findViewById(R.id.buyPriceInput);
        commissionInput = view.findViewById(R.id.commissionInput);
        targetInput = view.findViewById(R.id.targetInput);
        targetType = view.findViewById(R.id.targetType);
        calculateBtn = view.findViewById(R.id.calculateBtn);
        resultText = view.findViewById(R.id.resultText);

        // Устанавливаем значения по умолчанию
        quantityInput.setText("100");
        buyPriceInput.setText("150.0");
        commissionInput.setText("0.3");
        targetInput.setText("1000");
    }

    private void setupSpinner() {
        String[] targetTypes = {"Рубли", "Проценты"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, targetTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        targetType.setAdapter(adapter);
    }

    private void setupButtonListeners() {
        calculateBtn.setOnClickListener(v -> calculateOptimalSale());
    }

    private void calculateOptimalSale() {
        try {
            int quantity = Integer.parseInt(quantityInput.getText().toString());
            double buyPrice = Double.parseDouble(buyPriceInput.getText().toString());
            double commission = Double.parseDouble(commissionInput.getText().toString());
            double targetValue = Double.parseDouble(targetInput.getText().toString());
            String selectedType = targetType.getSelectedItem().toString();

            if (quantity <= 0 || buyPrice <= 0) {
                showError("Введите корректные значения");
                return;
            }

            double commissionRate = commission / 100.0;
            double totalPurchaseCost = (quantity * buyPrice) * (1 + commissionRate);

            double targetProfit;
            double actualPercent;

            if ("Проценты".equals(selectedType)) {
                targetProfit = (quantity * buyPrice) * (targetValue / 100.0);
                actualPercent = targetValue;
            } else {
                targetProfit = targetValue;
                actualPercent = (targetProfit / (quantity * buyPrice)) * 100.0;
            }

            double targetTotal = (totalPurchaseCost + targetProfit) / (1 - commissionRate);
            double targetPerShare = targetTotal / quantity;
            double growthTarget = ((targetPerShare / buyPrice) - 1) * 100.0;

            String result = String.format(
                "Цена для продажи: %s руб.\n" +
                "Необходимый рост: +%s%%\n\n" +
                "Целевая прибыль: %s руб.\n" +
                "Процент прибыли: %s%%",
                percentFormat.format(targetPerShare),
                percentFormat.format(growthTarget),
                decimalFormat.format(targetProfit),
                percentFormat.format(actualPercent)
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
