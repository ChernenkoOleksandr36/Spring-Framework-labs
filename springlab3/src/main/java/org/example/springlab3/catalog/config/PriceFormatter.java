package org.example.springlab3.catalog.config;

public class PriceFormatter {
    private final String currency;

    public PriceFormatter(String currency) {
        this.currency = currency;
    }

    public String format(double price) {
        return String.format("%.2f %s", price, currency);
    }
}
