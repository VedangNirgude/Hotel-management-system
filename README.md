Hotel Management System

A Java console application for managing hotel operations — room bookings, guest check-in/check-out, food ordering, billing, and housekeeping — built as a demonstration of core Object-Oriented Programming principles.

## Features
- **Room Management** – Track room availability, type (Single/Deluxe/Suite), and status (Available, Occupied, Housekeeping, Under Maintenance)
- **Booking System** – Handle online and walk-in bookings with dynamic pricing (weekend & seasonal rates)
- **Billing & Charges** – Polymorphic charge types (Food, Laundry, Room Service) computed via a shared `Priceable` interface
- **Restaurant Ordering** – Room service and dine-in food orders with itemized menus and order status tracking
- **Data Persistence** – Save/load hotel state using Java Serialization
- **Analytics-ready** – Generic `Pair` and `DataStore<T>` classes for flexible, type-safe data handling

## Concepts Demonstrated

| Concept | Where |
|---|---|
| Encapsulation | `Room`, `Booking`, `MenuItem` |
| Inheritance & Polymorphism | `ChargeItem` → `FoodCharge`, `LaundryCharge`, `RoomServiceCharge` |
| Interfaces | `Priceable` |
| Enums with constructors/methods | `RoomType`, `RoomStatus`, `PaymentMethod` |
| Generics (bounded types, generic classes) | `DataStore<T>`, `Pair<K,V>` |
| Collections (ArrayList, HashMap, Iterator) | `Room`, `FoodOrder`, `DataStore` |
| Serialization | `Room`, `Booking`, `FoodOrder`, `MenuItem` |

## Project Structure

```
hotel-management-system/
├── src/
│   └── com/
│       └── hotel/
│           ├── Main.java
│           ├── HotelService.java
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

## Getting Started

Compile the project:
```bash
javac -d out src/com/hotel/*.java
```

Run it:
```bash
java -cp out com.hotel.Main
```

## Tech Stack
- Java (core, no external dependencies)
- Standard collections framework (`ArrayList`, `HashMap`)
- `java.time` for date handling
- Java Serialization for persistence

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
 


