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

public class OrderbookAdapter extends RecyclerView.Adapter<OrderbookAdapter.VH> {

    private List<StocksApi.OrderRow> bids = new ArrayList<>();
    private List<StocksApi.OrderRow> asks = new ArrayList<>();

    public OrderbookAdapter(List<StocksApi.OrderRow> bids, List<StocksApi.OrderRow> asks) {
        if (bids != null) this.bids = bids;
        if (asks != null) this.asks = asks;
    }

    public void update(List<StocksApi.OrderRow> bids, List<StocksApi.OrderRow> asks) {
        this.bids = bids != null ? bids : new ArrayList<>();
        this.asks = asks != null ? asks : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_orderbook_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        String left = "", right = "";
        if (position < bids.size()) {
            StocksApi.OrderRow r = bids.get(position);
            left = String.format("%.2f × %d", r.price, r.qty);
        }
        if (position < asks.size()) {
            StocksApi.OrderRow r = asks.get(position);
            right = String.format("%.2f × %d", r.price, r.qty);
        }
        holder.left.setText(left);
        holder.right.setText(right);
    }

    @Override
    public int getItemCount() { return Math.max(bids.size(), asks.size()); }

    static class VH extends RecyclerView.ViewHolder {
        TextView left, right;
        VH(@NonNull View itemView) {
            super(itemView);
            left = itemView.findViewById(R.id.ob_left);
            right = itemView.findViewById(R.id.ob_right);
        }
    }
}
