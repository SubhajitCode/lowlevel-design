package org.hotelMgmt.enums;

public enum RoomType {
    SINGLE("Single Room", 50.0),
    DOUBLE("Double Room", 80.0),
    DELUXE("Deluxe Room", 120.0),
    SUITE("Suite", 200.0);

    private final String displayName;
    private final double basePrice;

    RoomType(String displayName, double basePrice) {
        this.displayName = displayName;
        this.basePrice = basePrice;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getBasePrice() {
        return basePrice;
    }
}