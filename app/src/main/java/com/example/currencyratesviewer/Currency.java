package com.example.currencyratesviewer;

public class Currency {
    private String code;
    private String rate;

    public Currency(String code, String rate) {
        this.code = code;
        this.rate = rate;
    }

    public String getCode() { return code; }
    public String getRate() { return rate; }

    @Override
    public String toString() {
        return code + " - " + rate;
    }
}