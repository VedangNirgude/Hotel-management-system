Hotel Management System

<img width="940" height="678" alt="image" src="https://github.com/user-attachments/assets/68c94ddd-abf9-4aa2-bb0b-bc0fab858bc1" />

A JavaFX desktop application for managing hotel operations — room bookings, guest check-in/check-out, food ordering, billing, and reporting — built as a demonstration of core Object-Oriented Programming and Java platform concepts.

Overview

The app opens as a tabbed desktop UI with five main sections:

| Tab | What it does |
|---|---|
| Rooms | Add rooms, update status (Available / Housekeeping / Under Maintenance), view per-room housekeeping logs |
| Booking | Book rooms for online/walk-in guests, with date-overlap validation and advance booking support |
| Checkout | Check out guests, calculate final bill (room charges + extras + food), select payment method |
| Food | Browse the restaurant menu by category, place room service / dine-in orders, track order status |
| Reports | View occupancy rate, total revenue, most-booked room type, and revenue breakdown by room type |

All data is auto-saved to disk every 60 seconds via a background thread, and reloaded automatically on the next launch — so nothing is lost between sessions.

Features
- Room Management – Track availability, type (Single / Deluxe / Suite), and status, with a per-room housekeeping note log
- Booking Engine – Validates guest details, phone format, and date conflicts before confirming a booking; supports future advance bookings
- Billing – Polymorphic charge types (Food, Laundry, Room Service) computed through a shared `Priceable` interface
- Restaurant Ordering – Category-based menu, per-order item tracking via `HashMap`, order status lifecycle (Pending → Preparing → Delivered)
- Reports & Analytics – Occupancy rate, total revenue, most-booked room type, and revenue-by-type breakdowns
- Persistence – Full application state (rooms, bookings, orders, menu) saved/loaded via Java Serialization
- Concurrency – Background auto-save thread with synchronized methods to keep room/booking operations thread-safe

Concepts Demonstrated

| Concept | Where |
|---|---|
| Encapsulation | `Room`, `Booking`, `MenuItem` |
| Inheritance & Polymorphism | `ChargeItem` → `FoodCharge`, `LaundryCharge`, `RoomServiceCharge` |
| Interfaces | `Priceable` |
| Enums with constructors/methods | `RoomType`, `RoomStatus`, `PaymentMethod` |
| Generics (bounded types, generic classes) | `DataStore<T>`, `Pair<K,V>` |
| Collections (ArrayList, HashMap, Iterator, Collections.sort) | `Room`, `FoodOrder`, `HotelService` |
| Multithreading & Synchronization | Background auto-save thread, `synchronized` methods in `HotelService` |
| Serialization | `Room`, `Booking`, `FoodOrder`, `MenuItem` |
| JavaFX UI (Controls, Layouts, Event Handling, TableView binding) | `Main` |

Project Structure

```
hotel-management-system/
├── src/
│   └── com/
│       └── hotel/
│           ├── Main.java              (JavaFX UI entry point)
│           ├── HotelService.java       (business logic layer)
│           ├── Room.java
│           ├── RoomStatus.java
│           ├── RoomType.java
│           ├── Booking.java
│           ├── ChargeItem.java
│           ├── ChargeSubclasses.java
│           ├── DataStore.java
│           ├── FoodOrder.java
│           ├── MenuItem.java
│           ├── Pair.java
│           ├── PaymentMethod.java
│           └── Priceable.java
├── .gitignore
└── README.md
```



Output:
Admin
<img width="940" height="678" alt="image" src="https://github.com/user-attachments/assets/68c94ddd-abf9-4aa2-bb0b-bc0fab858bc1" />


RoomBooking
<img width="940" height="557" alt="image" src="https://github.com/user-attachments/assets/0cc5bbaf-5b4c-4828-a79f-2a82f5a8c0a6" />
 

Billing
<img width="940" height="559" alt="image" src="https://github.com/user-attachments/assets/27fab025-e92e-4596-a901-17fc89556dff" />

 
Restaurant
<img width="940" height="558" alt="image" src="https://github.com/user-attachments/assets/40f91e1b-f216-4b58-830b-f793ff45c753" />
 

Analytics
<img width="940" height="589" alt="image" src="https://github.com/user-attachments/assets/cb712df2-7eb7-422d-baa5-3e2d588bed25" />
 


