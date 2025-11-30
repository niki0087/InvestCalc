package com.example.investcalc.stocks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.investcalc.R;

import java.util.ArrayList;
import java.util.List;

public class StocksAdapter extends RecyclerView.Adapter<StocksAdapter.VH> {

    public interface OnSelect { void onSelect(StockItem item); }

    private final List<StockItem> original = new ArrayList<>();
    private final List<StockItem> filtered = new ArrayList<>();
    private final OnSelect onSelect;
    private String currentQuery = "";

    public StocksAdapter(List<StockItem> items, OnSelect onSelect) {
        if (items != null) original.addAll(items);
        filtered.addAll(original);
        this.onSelect = onSelect;
    }

    public void update(List<StockItem> items) {
        original.clear();
        if (items != null) original.addAll(items);
        filter(currentQuery);
    }

    public void filter(String q) {
        currentQuery = q == null ? "" : q.trim().toLowerCase();
        filtered.clear();
        if (currentQuery.isEmpty()) {
            filtered.addAll(original);
        } else {
            for (StockItem s : original) {
                boolean matchesTicker = s.ticker != null && s.ticker.toLowerCase().contains(currentQuery);
                boolean matchesName = s.name != null && s.name.toLowerCase().contains(currentQuery);
                if (matchesTicker || matchesName) filtered.add(s);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stock, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        StockItem s = filtered.get(position);
        holder.ticker.setText(s.ticker != null ? s.ticker : "");
        holder.name.setText(s.name != null ? s.name : "");
        // В текущей структуре нет поля price — оставляем пустым или форматируем по необходимости
        holder.price.setText(""); // если хочу впоследствии — можно подставлять цену из другого источника
        holder.itemView.setOnClickListener(v -> {
            if (onSelect != null) onSelect.onSelect(s);
        });
    }

    @Override
    public int getItemCount() {
        return filtered.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView ticker, name, price;
        VH(@NonNull View itemView) {
            super(itemView);
            ticker = itemView.findViewById(R.id.stock_ticker);
            name = itemView.findViewById(R.id.stock_name);
            price = itemView.findViewById(R.id.stock_price); // если layout не содержит stock_price — создадим/поставим пустой
        }
    }
}
