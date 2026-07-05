package com.hotel;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public abstract class ChargeItem implements Priceable, Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

   
    private final String description;
    private final double amount;
    private final LocalDateTime timestamp;

  
    public ChargeItem(String description, double amount) {
        this.description = description;
        this.amount      = amount;
        this.timestamp   = LocalDateTime.now();
    }

    public abstract String getCategory();

 
    @Override
    public double calculatePrice() { return amount; }

    @Override
    public String getPriceBreakdown() {
        return getCategory() + " | " + description + " | ₹" + String.format("%.2f", amount);
    }


    public String        getDescription() { return description; }
    public double        getAmount()      { return amount;      }
    public LocalDateTime getTimestamp()   { return timestamp;   }
    public String        getTimeString()  { return timestamp.format(FMT); }
}
