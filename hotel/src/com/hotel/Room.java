package com.hotel;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Room.java
 * Model class with full encapsulation (Week 1).
 * Implements Serializable (Week 6).
 * Uses ArrayList for charge items (Week 8).
 */
public class Room implements Serializable {

    private static final long serialVersionUID = 1L;

    // Private fields (Week 1 - Encapsulation)
    private final int        roomNumber;
    private final RoomType   roomType;
    private       RoomStatus status;
    private       String     currentGuestName;
    private       String     currentGuestPhone;
    private       String     checkInDate;
    private       String     checkOutDate;
    private       String     bookingType;       // "ONLINE" or "WALK-IN"
    private       boolean    advanceBooked;
    private final ArrayList<ChargeItem> extraCharges; // Week 8 - ArrayList
    private final ArrayList<String>     housekeepingLog;
    private final ArrayList<FoodOrder>  roomFoodOrders;

    // Constructor (Week 1)
    public Room(int roomNumber, RoomType roomType) {
        this.roomNumber       = roomNumber;
        this.roomType         = roomType;
        this.status           = RoomStatus.AVAILABLE;
        this.extraCharges     = new ArrayList<>();
        this.housekeepingLog  = new ArrayList<>();
        this.roomFoodOrders   = new ArrayList<>();
    }

    // ── Business helpers ────────────────────────────────────────────────────

    /**
     * Calculates room price considering weekend & seasonal rates.
     * Weekend (Fri/Sat): +20%, December: +30%
     */
    public double calculateRoomPrice(int nights, java.time.LocalDate checkIn) {
        double base = roomType.getBasePrice() * nights;

        // Weekend pricing
        java.time.DayOfWeek day = checkIn.getDayOfWeek();
        boolean isWeekend = day == java.time.DayOfWeek.FRIDAY
                         || day == java.time.DayOfWeek.SATURDAY;
        if (isWeekend) base *= 1.20;

        // Seasonal pricing - December peak season
        if (checkIn.getMonthValue() == 12) base *= 1.30;

        return base;
    }

    public double getTotalExtraCharges() {
        // Runtime Polymorphism (Week 1) - calls overridden calculatePrice()
        return extraCharges.stream()
            .mapToDouble(ChargeItem::calculatePrice)
            .sum();
    }

    public void addExtraCharge(ChargeItem charge) {
        extraCharges.add(charge);
    }

    public void addHousekeepingNote(String note) {
        housekeepingLog.add(java.time.LocalDateTime.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM HH:mm"))
            + " - " + note);
    }

    public void addFoodOrder(FoodOrder order) {
        roomFoodOrders.add(order);
    }

    public double getTotalFoodCharges() {
        // Only bill for orders that have actually been delivered (Week 1 - Encapsulation)
        return roomFoodOrders.stream()
            .filter(o -> o.getStatus() == FoodOrder.OrderStatus.DELIVERED)
            .mapToDouble(FoodOrder::getTotal)
            .sum();
    }

    // ── Getters & Setters (Week 1 - Encapsulation) ──────────────────────────
    public int        getRoomNumber()       { return roomNumber;        }
    public RoomType   getRoomType()         { return roomType;          }
    public RoomStatus getStatus()           { return status;            }
    public String     getCurrentGuestName() { return currentGuestName;  }
    public String     getCurrentGuestPhone(){ return currentGuestPhone; }
    public String     getCheckInDate()      { return checkInDate;       }
    public String     getCheckOutDate()     { return checkOutDate;      }
    public String     getBookingType()      { return bookingType;       }
    public boolean    isAdvanceBooked()     { return advanceBooked;     }
    public ArrayList<ChargeItem> getExtraCharges()    { return extraCharges;    }
    public ArrayList<String>     getHousekeepingLog() { return housekeepingLog; }
    public ArrayList<FoodOrder>  getRoomFoodOrders()  { return roomFoodOrders;  }

    public void setStatus(RoomStatus status)                 { this.status            = status;       }
    public void setCurrentGuestName(String name)             { this.currentGuestName  = name;         }
    public void setCurrentGuestPhone(String phone)           { this.currentGuestPhone = phone;        }
    public void setCheckInDate(String date)                  { this.checkInDate       = date;         }
    public void setCheckOutDate(String date)                 { this.checkOutDate      = date;         }
    public void setBookingType(String type)                  { this.bookingType       = type;         }
    public void setAdvanceBooked(boolean advanceBooked)      { this.advanceBooked     = advanceBooked;}

    @Override
    public String toString() {
        return "Room #" + roomNumber + " [" + roomType + "] - " + status;
    }
}
