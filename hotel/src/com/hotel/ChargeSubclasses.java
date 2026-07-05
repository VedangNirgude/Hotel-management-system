package com.hotel;

/**
 * FoodCharge.java, LaundryCharge.java, RoomServiceCharge.java
 * Concrete subclasses demonstrating:
 *   - Inheritance (Week 1)
 *   - Method Overriding (Week 1)
 *   - Runtime Polymorphism (Week 1)
 */

class FoodCharge extends ChargeItem {
    private static final long serialVersionUID = 1L;
    private final int roomNumber;


    public FoodCharge(String description, double amount, int roomNumber) {
        super(description, amount);
        this.roomNumber = roomNumber;
    }

    public FoodCharge(String description, double amount) {
        this(description, amount, -1);
    }

    @Override 
    public String getCategory() { return "Food"; }

    public int getRoomNumber() { return roomNumber; }
}

class LaundryCharge extends ChargeItem {
    private static final long serialVersionUID = 1L;

    public LaundryCharge(String description, double amount) {
        super(description, amount);
    }

    @Override
    public String getCategory() { return "Laundry"; }
}

class RoomServiceCharge extends ChargeItem {
    private static final long serialVersionUID = 1L;

    public RoomServiceCharge(String description, double amount) {
        super(description, amount);
    }

    @Override
    public String getCategory() { return "Room Service"; }
}
