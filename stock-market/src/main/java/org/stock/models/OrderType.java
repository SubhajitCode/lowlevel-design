package org.stock.models;

public enum OrderType {
    BUY("BUY"),
    SELL("SELL"),
    STOP("STOP");

    private final String label;

    OrderType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
