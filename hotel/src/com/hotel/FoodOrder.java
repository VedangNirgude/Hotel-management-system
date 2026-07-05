package com.hotel;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * FoodOrder.java
 * Links a restaurant food order to a room number.
 * Uses HashMap (Week 8), ArrayList (Week 8), Serialization (Week 6)
 */
public class FoodOrder implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public enum OrderStatus { PENDING, PREPARING, DELIVERED, CANCELLED }

    private static int counter = 1;

    /** Called on startup to restore the counter from saved data. */
    public static void setCounter(int value) { counter = value; }

    private final int             orderId;
    private final int             roomNumber;    // -1 = dine-in (no room)
    private final HashMap<MenuItem, Integer> items; // item → quantity (Week 8 - HashMap)
    private       OrderStatus     status;
    private final LocalDateTime   orderedAt;

    public FoodOrder(int roomNumber) {
        this.orderId    = counter++;
        this.roomNumber = roomNumber;
        this.items      = new HashMap<>();
        this.status     = OrderStatus.PENDING;
        this.orderedAt  = LocalDateTime.now();
    }

    // Add item with quantity
    public void addItem(MenuItem item, int qty) {
        items.merge(item, qty, Integer::sum); // HashMap usage (Week 8)
    }

    // Calculate total using Runtime Polymorphism via Priceable
    public double getTotal() {
        return items.entrySet().stream()
            .mapToDouble(e -> e.getKey().getPrice() * e.getValue())
            .sum();
    }

    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<MenuItem, Integer> e : items.entrySet()) {
            sb.append("  ").append(e.getKey().getName())
              .append(" x").append(e.getValue())
              .append(" = ₹").append(String.format("%.2f", e.getKey().getPrice() * e.getValue()))
              .append("\n");
        }
        return sb.toString();
    }

    // Getters & Setters
    public int                      getOrderId()    { return orderId;    }
    public int                      getRoomNumber() { return roomNumber; }
    public HashMap<MenuItem,Integer> getItems()     { return items;      }
    public OrderStatus              getStatus()     { return status;     }
    public void                     setStatus(OrderStatus s) { this.status = s; }
    public String                   getOrderedAt()  { return orderedAt.format(FMT); }

    @Override
    public String toString() {
        return "Order #" + orderId + " | Room " + (roomNumber == -1 ? "Dine-in" : roomNumber)
             + " | ₹" + String.format("%.2f", getTotal()) + " | " + status;
    }
}
