package com.example.investcalc.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;
import com.example.investcalc.R;
import java.text.DecimalFormat;

public class NetProfitFragment extends Fragment {

    private EditText quantityInput, buyPriceInput, sellPriceInput, commissionInput;
    private Button calculateBtn;
    private TextView resultText;
    private DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
    private DecimalFormat percentFormat = new DecimalFormat("0.00");

    public NetProfitFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_net_profit, container, false);

        initializeViews(view);
        setupButtonListeners();

        return view;
    }

    private void initializeViews(View view) {
        quantityInput = view.findViewById(R.id.quantityInput);
        buyPriceInput = view.findViewById(R.id.buyPriceInput);
        sellPriceInput = view.findViewById(R.id.sellPriceInput);
        commissionInput = view.findViewById(R.id.commissionInput);
        calculateBtn = view.findViewById(R.id.calculateBtn);
        resultText = view.findViewById(R.id.resultText);

        quantityInput.setText("100");
        buyPriceInput.setText("150.0");
        sellPriceInput.setText("180.0");
        commissionInput.setText("0.3");
    }

    private void setupButtonListeners() {
        calculateBtn.setOnClickListener(v -> calculateNetProfit());
    }

    private void calculateNetProfit() {
        try {
            int quantity = Integer.parseInt(quantityInput.getText().toString());
            double buyPrice = Double.parseDouble(buyPriceInput.getText().toString());
            double sellPrice = Double.parseDouble(sellPriceInput.getText().toString());
            double commission = Double.parseDouble(commissionInput.getText().toString());

            if (quantity <= 0 || buyPrice <= 0 || sellPrice <= 0) {
                showError("Введите корректные значения");
                return;
            }

            double commissionRate = commission / 100.0;

            // Расчет затрат на покупку
            double totalBuyCost = (quantity * buyPrice) * (1 + commissionRate);

            // Расчет выручки от продажи
            double totalSellRevenue = (quantity * sellPrice) * (1 - commissionRate);

            // Чистая прибыль
            double netProfit = totalSellRevenue - totalBuyCost;
            double netProfitPercent = (netProfit / totalBuyCost) * 100.0;

            // Общий рост в процентах
            double totalGrowth = ((sellPrice / buyPrice) - 1) * 100.0;

            String result = String.format(
                "Затраты на покупку: %s руб.\n" +
                "Выручка от продажи: %s руб.\n\n" +
                "Чистая прибыль: %s руб.\n" +
                "Доходность: %s%%\n\n" +
                "Рост цены акции: +%s%%",
                decimalFormat.format(totalBuyCost),
                decimalFormat.format(totalSellRevenue),
                decimalFormat.format(netProfit),
                percentFormat.format(netProfitPercent),
                percentFormat.format(totalGrowth)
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
