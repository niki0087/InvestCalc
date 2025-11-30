package com.example.investcalc.stocks;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

/**
 * Простой сетевой клиент (HttpURLConnection).
 * Пытается несколько публичных endpoints и парсит гибко.
 * Возвращает фоллбек-список, если сеть недоступна.
 */
public class StocksApi {

    private final Handler ui = new Handler(Looper.getMainLooper());

    public interface StocksCallback { void onResult(ArrayList<StockItem> items); }
    public interface CandlesCallback { void onResult(ArrayList<Candle> candles); }
    public interface OrderbookCallback { void onResult(ArrayList<OrderRow> bids, ArrayList<OrderRow> asks); }

    public static class Candle {
        public final String time;
        public final double o, h, l, c;
        public final long v;
        public Candle(String time, double o, double h, double l, double c, long v) {
            this.time = time; this.o=o; this.h=h; this.l=l; this.c=c; this.v=v;
        }
    }

    public static class OrderRow {
        public final double price;
        public final long qty;
        public OrderRow(double price, long qty){ this.price=price; this.qty=qty; }
    }

    // Возможные публичные endpoints (меняются со временем): пробуем последовательно
    private static final String[] STOCKS_URLS = new String[] {
            "https://api-invest.tinkoff.ru/market/stocks",
            "https://api.tinkoff.ru/market/stocks",
            "https://api.tbank.ru/invest/market/stocks"
    };

    public void loadStocks(StocksCallback cb) {
        new Thread(() -> {
            ArrayList<StockItem> out = new ArrayList<>();
            for (String u : STOCKS_URLS) {
                try {
                    URL url = new URL(u);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(4000);
                    conn.setReadTimeout(6000);
                    int code = conn.getResponseCode();
                    if (code >= 200 && code < 300) {
                        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String l;
                        while ((l = br.readLine()) != null) sb.append(l);
                        br.close();
                        String json = sb.toString();
                        // Попробуем найти массив payload / instruments / data / root array
                        JSONArray arr = null;
                        JSONObject root = new JSONObject(json);
                        if (root.has("payload") && root.get("payload") instanceof JSONArray) arr = root.getJSONArray("payload");
                        else if (root.has("payload") && root.get("payload") instanceof JSONObject) {
                            JSONObject p = root.getJSONObject("payload");
                            if (p.has("instruments")) arr = p.getJSONArray("instruments");
                        } else if (root.has("instruments")) arr = root.getJSONArray("instruments");
                        else if (root.has("data")) arr = root.getJSONArray("data");
                        else {
                            try { arr = new JSONArray(json); } catch (Exception ignore) { arr = null; }
                        }
                        if (arr != null) {
                            for (int i=0;i<arr.length();i++){
                                JSONObject o = arr.getJSONObject(i);
                                String figi = o.has("figi") ? o.optString("figi","") : o.optString("uid", "");
                                String ticker = o.has("ticker") ? o.optString("ticker","") : o.optString("symbol", "");
                                String name = o.has("name") ? o.optString("name", ticker) : o.optString("title", ticker);
                                if (ticker!=null && !ticker.isEmpty()) out.add(new StockItem(figi, ticker, name));
                            }
                        }
                    }
                } catch (Exception ignored) {}
                if (!out.isEmpty()) break;
            }

            // fallback
            if (out.isEmpty()) {
                out.add(new StockItem("BBG004730N88","GAZP","Gazprom"));
                out.add(new StockItem("BBG004S68545","SBER","Sberbank"));
                out.add(new StockItem("BBG000B9XRY4","AAPL","Apple Inc."));
                out.add(new StockItem("BBG000B9XRY5","MSFT","Microsoft"));
            }

            ui.post(() -> cb.onResult(out));
        }).start();
    }

    // Простой загрузчик свечей (в формате ISO time)
    // interval: "1min","1h","1d" или API-значения («1m», «1d», и т.д.) — мы передаём то, что просишь.
    public void loadCandles(String figi, String fromIso, String toIso, String interval, CandlesCallback cb) {
        new Thread(() -> {
            ArrayList<Candle> out = new ArrayList<>();
            try {
                String urlStr = String.format("https://api-invest.tinkoff.ru/market/candles?figi=%s&from=%s&to=%s&interval=%s",
                        figi, fromIso, toIso, interval);
                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(4000);
                conn.setReadTimeout(6000);
                int code = conn.getResponseCode();
                if (code >=200 && code<300) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb=new StringBuilder(); String l;
                    while ((l = br.readLine()) != null) sb.append(l);
                    br.close();
                    JSONObject root = new JSONObject(sb.toString());
                    JSONArray arr = null;
                    if (root.has("payload") && root.get("payload") instanceof JSONObject) {
                        JSONObject p = root.getJSONObject("payload");
                        if (p.has("candles")) arr = p.getJSONArray("candles");
                    } else if (root.has("candles")) arr = root.getJSONArray("candles");
                    else {
                        // try root array
                        try { arr = new JSONArray(sb.toString()); } catch (Exception ignore) { arr = null; }
                    }
                    if (arr!=null) {
                        for (int i=0;i<arr.length();i++){
                            JSONObject c = arr.getJSONObject(i);
                            String time = c.has("time") ? c.optString("time","") : c.optString("t","");
                            double o = c.has("o")?c.optDouble("o",0):c.optDouble("open",0);
                            double h = c.has("h")?c.optDouble("h",0):c.optDouble("high",0);
                            double l_ = c.has("l")?c.optDouble("l",0):c.optDouble("low",0);
                            double cprice = c.has("c")?c.optDouble("c",0):c.optDouble("close",0);
                            long v = c.has("v")?c.optLong("v",0):c.optLong("volume",0);
                            out.add(new Candle(time,o,h,l_,cprice,v));
                        }
                    }
                }
            } catch (Exception ignored){}
            ui.post(() -> cb.onResult(out));
        }).start();
    }

    // Orderbook (поллинг)
    public void loadOrderbook(String figi, int depth, OrderbookCallback cb) {
        new Thread(() -> {
            ArrayList<OrderRow> bids = new ArrayList<>();
            ArrayList<OrderRow> asks = new ArrayList<>();
            try {
                String urlStr = String.format("https://api-invest.tinkoff.ru/market/orderbook?figi=%s&depth=%d", figi, depth);
                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(4000);
                conn.setReadTimeout(6000);
                int code = conn.getResponseCode();
                if (code>=200 && code<300) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb=new StringBuilder(); String l;
                    while ((l = br.readLine()) != null) sb.append(l);
                    br.close();
                    JSONObject root = new JSONObject(sb.toString());
                    JSONArray bidsArr = null, asksArr = null;
                    if (root.has("payload") && root.get("payload") instanceof JSONObject) {
                        JSONObject p = root.getJSONObject("payload");
                        if (p.has("bids")) bidsArr = p.getJSONArray("bids");
                        if (p.has("asks")) asksArr = p.getJSONArray("asks");
                    } else {
                        if (root.has("bids")) bidsArr = root.getJSONArray("bids");
                        if (root.has("asks")) asksArr = root.getJSONArray("asks");
                    }
                    if (bidsArr!=null) {
                        for (int i=0;i<bidsArr.length();i++){
                            Object obj = bidsArr.get(i);
                            if (obj instanceof JSONObject) {
                                JSONObject o = (JSONObject)obj;
                                double price = o.optDouble("price", o.optDouble("value",0));
                                long q = o.optLong("quantity", o.optLong("size",0));
                                bids.add(new OrderRow(price,q));
                            } else if (obj instanceof JSONArray) {
                                JSONArray a = (JSONArray)obj;
                                double price = a.optDouble(0,0);
                                long q = a.optLong(1,0);
                                bids.add(new OrderRow(price,q));
                            }
                        }
                    }
                    if (asksArr!=null) {
                        for (int i=0;i<asksArr.length();i++){
                            Object obj = asksArr.get(i);
                            if (obj instanceof JSONObject) {
                                JSONObject o = (JSONObject)obj;
                                double price = o.optDouble("price", o.optDouble("value",0));
                                long q = o.optLong("quantity", o.optLong("size",0));
                                asks.add(new OrderRow(price,q));
                            } else if (obj instanceof JSONArray) {
                                JSONArray a = (JSONArray)obj;
                                double price = a.optDouble(0,0);
                                long q = a.optLong(1,0);
                                asks.add(new OrderRow(price,q));
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}
            ArrayList<OrderRow> b = bids, a = asks;
            ui.post(() -> cb.onResult(b,a));
        }).start();
    }
}
