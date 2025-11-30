package com.example.investcalc.stocks;

import java.util.ArrayList;
import java.util.List;

public class OrderbookModel {

    public static class Level {
        private double price;
        private int volume;

        public Level(double price, int volume) {
            this.price = price;
            this.volume = volume;
        }

        public double getPrice() {
            return price;
        }

        public int getVolume() {
            return volume;
        }
    }

    private final List<Level> bids = new ArrayList<>();
    private final List<Level> asks = new ArrayList<>();

    public void addBid(double price, int volume) {
        bids.add(new Level(price, volume));
    }

    public void addAsk(double price, int volume) {
        asks.add(new Level(price, volume));
    }

    public List<Level> getBids() {
        return bids;
    }

    public List<Level> getAsks() {
        return asks;
    }

    public String getFormattedBids() {
        StringBuilder sb = new StringBuilder();
        for (Level l : bids) {
            sb.append(String.format("Цена: %.2f | Объём: %d\n", l.getPrice(), l.getVolume()));
        }
        return sb.toString();
    }

    public String getFormattedAsks() {
        StringBuilder sb = new StringBuilder();
        for (Level l : asks) {
            sb.append(String.format("Цена: %.2f | Объём: %d\n", l.getPrice(), l.getVolume()));
        }
        return sb.toString();
    }
}
