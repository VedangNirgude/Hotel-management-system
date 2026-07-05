package com.hotel;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Booking.java
 * Stores a completed or active booking record.
 * Serialization (Week 6), Encapsulation (Week 1)
 */
public class Booking implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public enum BookingStatus { CONFIRMED, CANCELLED, CHECKED_OUT }

    private static int counter = 1000;

    /** Called on startup to restore the counter from saved data. */
    public static void setCounter(int value) { counter = value; }

    private final int           bookingId;
    private final int           roomNumber;
    private final RoomType      roomType;
    private final String        guestName;
    private final String        guestPhone;
    private final LocalDate     checkIn;
    private final LocalDate     checkOut;
    private final int           nights;
    private final String        bookingType;   // ONLINE / WALK-IN
    private       BookingStatus status;
    private       PaymentMethod paymentMethod;
    private       double        totalAmount;

    // Constructor (Week 1)
    public Booking(int roomNumber, RoomType roomType, String guestName,
                   String guestPhone, LocalDate checkIn, LocalDate checkOut,
                   String bookingType) {
        this.bookingId   = counter++;
        this.roomNumber  = roomNumber;
        this.roomType    = roomType;
        this.guestName   = guestName;
        this.guestPhone  = guestPhone;
        this.checkIn     = checkIn;
        this.checkOut    = checkOut;
        this.nights      = (int) java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        this.bookingType = bookingType;
        this.status      = BookingStatus.CONFIRMED;
    }

    // Getters
    public int           getBookingId()     { return bookingId;     }
    public int           getRoomNumber()    { return roomNumber;    }
    public RoomType      getRoomType()      { return roomType;      }
    public String        getGuestName()     { return guestName;     }
    public String        getGuestPhone()    { return guestPhone;    }
    public LocalDate     getCheckIn()       { return checkIn;       }
    public LocalDate     getCheckOut()      { return checkOut;      }
    public int           getNights()        { return nights;        }
    public String        getBookingType()   { return bookingType;   }
    public BookingStatus getStatus()        { return status;        }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public double        getTotalAmount()   { return totalAmount;   }

    public String getCheckInStr()  { return checkIn.format(FMT);  }
    public String getCheckOutStr() { return checkOut.format(FMT); }

    public void setStatus(BookingStatus status)             { this.status        = status;        }
    public void setPaymentMethod(PaymentMethod method)      { this.paymentMethod = method;        }
    public void setTotalAmount(double totalAmount)          { this.totalAmount   = totalAmount;   }

    @Override
    public String toString() {
        return "Booking #" + bookingId + " | Room " + roomNumber
             + " | " + guestName + " | " + checkIn.format(FMT)
             + " → " + checkOut.format(FMT) + " | " + status;
    }
}
