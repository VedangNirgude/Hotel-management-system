package com.hotel;

import java.io.Serializable;

/**
 * MenuItem.java
 * Represents a single item on the hotel restaurant menu.
 * Encapsulation (Week 1), Serialization (Week 6)
 */
public class MenuItem implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Category { BREAKFAST, LUNCH, DINNER, SNACKS, BEVERAGES }

    private final String   name;
    private final double   price;
    private final Category category;
    private boolean        available;

    // Constructor (Week 1)
    public MenuItem(String name, double price, Category category) {
        this.name      = name;
        this.price     = price;
        this.category  = category;
        this.available = true;
    }

    // Getters & Setters (Week 1 - Encapsulation)
    public String   getName()      { return name;      }
    public double   getPrice()     { return price;     }
    public Category getCategory()  { return category;  }
    public boolean  isAvailable()  { return available; }
    public void     setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return name + " [" + category + "] ₹" + String.format("%.2f", price);
    }
}
