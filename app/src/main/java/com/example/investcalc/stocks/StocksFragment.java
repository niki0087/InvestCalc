package com.example.investcalc.stocks;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.investcalc.R;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class StocksFragment extends Fragment {

    private StocksAdapter adapter;
    private ProgressBar progress;
    private EditText search;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_stocks, container, false);

        RecyclerView rv = root.findViewById(R.id.stocks_list);
        progress = root.findViewById(R.id.stocks_progress);
        search = root.findViewById(R.id.search_stock);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new StocksAdapter(new ArrayList<>(), item -> {
            // переходим в детали — если figi есть, используем его, иначе ticker
            String id = item.figi != null && !item.figi.isEmpty() ? item.figi : item.ticker;
            StockDetailsFragment frag = StockDetailsFragment.newInstance(id);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, frag)
                    .addToBackStack(null)
                    .commit();
        });
        rv.setAdapter(adapter);

        // Поиск
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadStocks();

        return root;
    }

    private void loadStocks() {
        progress.setVisibility(View.VISIBLE);
        // fallback — читать из assets/stocks.json
        try {
            List<StockItem> list = readStocksFromAssets(requireContext(), "stocks.json");
            adapter.update(list);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            progress.setVisibility(View.GONE);
        }
    }

    private List<StockItem> readStocksFromAssets(Context ctx, String name) {
        try {
            InputStream is = ctx.getAssets().open(name);
            InputStreamReader r = new InputStreamReader(is);
            Type t = new TypeToken<ArrayList<StockItem>>(){}.getType();
            List<StockItem> list = new Gson().fromJson(r, t);
            r.close();
            return list != null ? list : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
