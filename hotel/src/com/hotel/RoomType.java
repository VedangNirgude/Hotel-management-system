package com.hotel;

/**
 * RoomType.java
 * Enum with constructor and methods (Week 2 - Enum Constructors and Methods)
 */
public enum RoomType {
    SINGLE("Single", 1500.0, 1),
    DELUXE("Deluxe", 3000.0, 2),
    SUITE("Suite", 6000.0, 4);

    private final String displayName;
    private final double basePrice;
    private final int capacity;

    // Enum Constructor (Week 2)
    RoomType(String displayName, double basePrice, int capacity) {
        this.displayName = displayName;
        this.basePrice   = basePrice;
        this.capacity    = capacity;
    }

    // Enum Methods (Week 2)
    public String getDisplayName() { return displayName; }
    public double getBasePrice()   { return basePrice;   }
    public int    getCapacity()    { return capacity;    }

    @Override
    public String toString() { return displayName; }
}
