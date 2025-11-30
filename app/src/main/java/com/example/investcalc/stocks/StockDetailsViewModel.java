package com.example.investcalc.stocks;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.gson.Gson;

import java.io.InputStream;
import java.io.InputStreamReader;

public class StockDetailsViewModel extends ViewModel {

    private final MutableLiveData<StockItem> details = new MutableLiveData<>();

    public LiveData<StockItem> getDetails() { return details; }

    public void loadDetails(Context ctx, String idOrFigi) {
        try {
            // читаем из assets/stock_details/{idOrFigi}.json если есть
            InputStream is = ctx.getAssets().open("stock_details/" + idOrFigi + ".json");
            InputStreamReader r = new InputStreamReader(is);
            StockItem item = new Gson().fromJson(r, StockItem.class);
            r.close();
            details.postValue(item);
        } catch (Exception e) {
            e.printStackTrace();
            details.postValue(null);
        }
    }
}
