package com.example.investcalc.stocks;

public class StockItem {
    // публичные поля — код в проекте использует прямой доступ к ним
    public final String figi;
    public final String ticker;
    public final String name;

    // конструктор, который используется в StocksApi
    public StockItem(String figi, String ticker, String name) {
        this.figi = figi;
        this.ticker = ticker;
        this.name = name;
    }

    // пустого конструктора нет — не нужен для текущей логики
}
