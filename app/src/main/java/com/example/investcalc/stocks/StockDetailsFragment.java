package com.example.investcalc.stocks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.investcalc.R;

public class StockDetailsFragment extends Fragment {

    private static final String ARG_ID = "stock_id";

    public static StockDetailsFragment newInstance(String id) {
        StockDetailsFragment f = new StockDetailsFragment();
        Bundle b = new Bundle();
        b.putString(ARG_ID, id);
        f.setArguments(b);
        return f;
    }

    private StockDetailsViewModel vm;
    private TextView nameTv, tickerTv, priceTv, noDataTv;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_stock_details, container, false);
        nameTv = root.findViewById(R.id.detail_name);
        tickerTv = root.findViewById(R.id.detail_ticker);
        priceTv = root.findViewById(R.id.detail_price);
        noDataTv = root.findViewById(R.id.detail_no_data);

        vm = new ViewModelProvider(this).get(StockDetailsViewModel.class);
        String id = getArguments() != null ? getArguments().getString(ARG_ID) : null;
        vm.getDetails().observe(getViewLifecycleOwner(), item -> {
            if (item == null) {
                noDataTv.setVisibility(View.VISIBLE);
                nameTv.setVisibility(View.GONE);
                tickerTv.setVisibility(View.GONE);
                priceTv.setVisibility(View.GONE);
            } else {
                noDataTv.setVisibility(View.GONE);
                nameTv.setVisibility(View.VISIBLE);
                tickerTv.setVisibility(View.VISIBLE);
                priceTv.setVisibility(View.VISIBLE);

                nameTv.setText(item.name != null ? item.name : "");
                tickerTv.setText(item.ticker != null ? item.ticker : "");
                // в текущем StockItem нет price — оставляем пустым
                priceTv.setText("");
            }
        });

        if (id != null) {
            vm.loadDetails(requireContext(), id);
        } else {
            noDataTv.setVisibility(View.VISIBLE);
        }

        return root;
    }
}
