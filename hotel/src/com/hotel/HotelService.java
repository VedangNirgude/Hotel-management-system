package com.hotel;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * HotelService.java
 * Central business logic class for the Hotel Management System.
 *
 * Concepts used:
 *   Week 1  - OOP (Encapsulation, Polymorphism, Interfaces)
 *   Week 3  - Multithreading (background auto-save thread)
 *   Week 4  - Synchronization (thread-safe room operations)
 *   Week 6  - Serialization / Deserialization (persistence)
 *   Week 7  - Generics (DataStore<T>, Pair<K,V>)
 *   Week 8  - Collections (ArrayList, HashMap, Collections.sort, Iterator)
 */
public class HotelService {

    // ── Generic DataStores (Week 7) ──────────────────────────────────────────
    private final DataStore<Room>      roomStore    = new DataStore<>();
    private final DataStore<Booking>   bookingStore = new DataStore<>();
    private final DataStore<FoodOrder> orderStore   = new DataStore<>();

    // Menu uses ArrayList (Week 8)
    private final ArrayList<MenuItem> menu = new ArrayList<>();

    private static final String DATA_FILE = "hotel_data.ser";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // ── Constructor ──────────────────────────────────────────────────────────
    public HotelService() {
        loadFromFile();
        if (roomStore.isEmpty()) seedDefaultRooms();
        if (menu.isEmpty())      seedDefaultMenu();
        startAutoSaveThread(); // Week 3 - Multithreading
    }

    // ── Week 3: Multithreading - auto-save every 60 seconds ─────────────────
    private void startAutoSaveThread() {
        Thread autoSave = new Thread(() -> { // Runnable via lambda (Week 3)
            while (true) {
                try {
                    Thread.sleep(60_000); // Thread.sleep (Week 3)
                    saveToFile();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        autoSave.setDaemon(true); // Won't block JVM shutdown
        autoSave.setName("AutoSave-Thread");
        autoSave.start();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ROOM MANAGEMENT
    // ══════════════════════════════════════════════════════════════════════════

    // Week 4: synchronized method - prevents race conditions
    public synchronized String addRoom(int roomNumber, RoomType type) {
        if (findRoom(roomNumber) != null)
            return "ERROR: Room #" + roomNumber + " already exists.";
        roomStore.add(new Room(roomNumber, type));
        saveToFile();
        return "SUCCESS: Room #" + roomNumber + " (" + type + ") added.";
    }

    public synchronized String updateRoomStatus(int roomNumber, RoomStatus newStatus, String note) {
        Room room = findRoom(roomNumber);
        if (room == null) return "ERROR: Room #" + roomNumber + " not found.";
        if (room.getStatus() == RoomStatus.OCCUPIED && newStatus != RoomStatus.OCCUPIED)
            return "ERROR: Cannot change status of an occupied room directly. Checkout first.";
        room.setStatus(newStatus);
        if (note != null && !note.isBlank())
            room.addHousekeepingNote(note);
        saveToFile();
        return "SUCCESS: Room #" + roomNumber + " status updated to " + newStatus + ".";
    }

    public String addHousekeepingNote(int roomNumber, String note) {
        Room room = findRoom(roomNumber);
        if (room == null) return "ERROR: Room #" + roomNumber + " not found.";
        room.addHousekeepingNote(note);
        saveToFile();
        return "SUCCESS: Note added to Room #" + roomNumber + ".";
    }

    // ══════════════════════════════════════════════════════════════════════════
    // RESERVATION / BOOKING SYSTEM
    // ══════════════════════════════════════════════════════════════════════════

    public synchronized String bookRoom(int roomNumber, String guestName, String guestPhone,
                                        String checkInStr, String checkOutStr,
                                        String bookingType, boolean advance) {
        Room room = findRoom(roomNumber);
        if (room == null) return "ERROR: Room #" + roomNumber + " not found.";

        // Advance booking is allowed on occupied rooms, but not on maintenance rooms
        if (!advance && room.getStatus() == RoomStatus.OCCUPIED)
            return "ERROR: Room #" + roomNumber + " is already occupied. Use Advance Booking.";
        if (room.getStatus() == RoomStatus.UNDER_MAINTENANCE)
            return "ERROR: Room #" + roomNumber + " is under maintenance.";
        if (guestName == null || guestName.isBlank())
            return "ERROR: Guest name cannot be empty.";

        // Phone validation — exactly 10 digits
        if (guestPhone == null || !guestPhone.trim().matches("\\d{10}"))
            return "ERROR: Phone number must be exactly 10 digits.";

        try {
            LocalDate checkIn  = LocalDate.parse(checkInStr,  DATE_FMT);
            LocalDate checkOut = LocalDate.parse(checkOutStr, DATE_FMT);
            if (!checkOut.isAfter(checkIn))
                return "ERROR: Check-out must be after check-in.";

            // Advance booking must have a future check-in date
            if (advance && !checkIn.isAfter(LocalDate.now()))
                return "ERROR: Advance booking check-in must be a future date.";

            // Date collision check — reject if any confirmed booking for this room overlaps
            for (Booking b : bookingStore.getAll()) {
                if (b.getRoomNumber() == roomNumber
                        && b.getStatus() == Booking.BookingStatus.CONFIRMED) {
                    // Overlap condition: new check-in < existing check-out AND new check-out > existing check-in
                    boolean overlaps = checkIn.isBefore(b.getCheckOut())
                                    && checkOut.isAfter(b.getCheckIn());
                    if (overlaps)
                        return "ERROR: Dates clash with existing Booking #" + b.getBookingId()
                            + " (" + b.getCheckInStr() + " → " + b.getCheckOutStr()
                            + ") for " + b.getGuestName() + ".";
                }
            }

            // Create booking record
            Booking booking = new Booking(roomNumber, room.getRoomType(),
                guestName, guestPhone.trim(), checkIn, checkOut, bookingType);
            bookingStore.add(booking);

            // Only update room status for immediate (non-advance) bookings
            if (!advance) {
                room.setStatus(RoomStatus.OCCUPIED);
                room.setCurrentGuestName(guestName);
                room.setCurrentGuestPhone(guestPhone.trim());
                room.setCheckInDate(checkInStr);
                room.setCheckOutDate(checkOutStr);
            }
            room.setBookingType(bookingType);
            room.setAdvanceBooked(advance);

            saveToFile();
            return "SUCCESS: Booking #" + booking.getBookingId()
                + " confirmed for " + guestName
                + (advance ? " (Advance Booking — Check-in: " + checkInStr + ")" : "") + ".";
        } catch (Exception e) {
            return "ERROR: Invalid date format. Use dd-MM-yyyy.";
        }
    }

    public synchronized String cancelBooking(int bookingId) {
        // Iterator usage (Week 8)
        Iterator<Booking> it = bookingStore.iterator();
        while (it.hasNext()) {
            Booking b = it.next();
            if (b.getBookingId() == bookingId) {
                if (b.getStatus() == Booking.BookingStatus.CANCELLED)
                    return "ERROR: Booking #" + bookingId + " is already cancelled.";
                b.setStatus(Booking.BookingStatus.CANCELLED);
                Room room = findRoom(b.getRoomNumber());
                if (room != null && room.getStatus() == RoomStatus.OCCUPIED) {
                    room.setStatus(RoomStatus.AVAILABLE);
                    room.setCurrentGuestName(null);
                    room.setCurrentGuestPhone(null);
                }
                saveToFile();
                return "SUCCESS: Booking #" + bookingId + " cancelled.";
            }
        }
        return "ERROR: Booking #" + bookingId + " not found.";
    }

    // ══════════════════════════════════════════════════════════════════════════
    // BILLING & PAYMENT
    // ══════════════════════════════════════════════════════════════════════════

    public String removeExtraCharge(int roomNumber, int index) {
        Room room = findRoom(roomNumber);
        if (room == null) return "ERROR: Room #" + roomNumber + " not found.";
        ArrayList<ChargeItem> charges = room.getExtraCharges();
        if (index < 0 || index >= charges.size())
            return "ERROR: Invalid charge number. Valid range: 1–" + charges.size() + ".";
        ChargeItem removed = charges.remove(index);
        saveToFile();
        return "SUCCESS: Removed charge '" + removed.getDescription() + "' (₹"
             + String.format("%.2f", removed.getAmount()) + ") from Room #" + roomNumber + ".";
    }

    public String removeMenuItem(String name) {
        if (name == null || name.isBlank()) return "ERROR: Item name cannot be empty.";
        MenuItem item = findMenuItem(name);
        if (item == null) return "ERROR: Menu item '" + name + "' not found.";
        menu.remove(item);
        saveToFile();
        return "SUCCESS: '" + name + "' removed from menu.";
    }


    public String addExtraCharge(int roomNumber, String type, String description, double amount) {
        Room room = findRoom(roomNumber);
        if (room == null) return "ERROR: Room #" + roomNumber + " not found.";
        if (amount <= 0)  return "ERROR: Amount must be positive.";

        // Runtime Polymorphism (Week 1) - ChargeItem subtype chosen at runtime
        ChargeItem charge = switch (type.toUpperCase()) {
            case "FOOD"         -> new FoodCharge(description, amount, roomNumber);
            case "LAUNDRY"      -> new LaundryCharge(description, amount);
            case "ROOM SERVICE" -> new RoomServiceCharge(description, amount);
            default             -> new RoomServiceCharge(description, amount);
        };
        room.addExtraCharge(charge);
        saveToFile();
        return "SUCCESS: ₹" + String.format("%.2f", amount) + " " + type + " charge added to Room #" + roomNumber + ".";
    }

    public synchronized String checkout(int roomNumber, PaymentMethod payment) {
        Room room = findRoom(roomNumber);
        if (room == null) return "ERROR: Room #" + roomNumber + " not found.";
        if (room.getStatus() != RoomStatus.OCCUPIED)
            return "ERROR: Room #" + roomNumber + " is not currently occupied.";

        // Auto-calculate nights from stored check-in date
        LocalDate checkIn;
        try {
            checkIn = LocalDate.parse(room.getCheckInDate(), DATE_FMT);
        } catch (Exception ex) {
            checkIn = LocalDate.now().minusDays(1);
        }
        LocalDate today = LocalDate.now();
        int nights = (int) java.time.temporal.ChronoUnit.DAYS.between(checkIn, today);
        if (nights <= 0) nights = 1; // minimum 1 night

        // Calculate room charges with pricing rules
        double roomCharge  = room.calculateRoomPrice(nights, checkIn);
        double extraCharge = room.getTotalExtraCharges();
        double foodCharge  = room.getTotalFoodCharges();
        double total       = roomCharge + extraCharge + foodCharge;

        // Mark the current guest's booking as checked out
        bookingStore.getAll().stream()
            .filter(b -> b.getRoomNumber() == roomNumber
                      && b.getStatus() == Booking.BookingStatus.CONFIRMED
                      && !b.getCheckIn().isAfter(today)) // only current (not future) booking
            .reduce((a, b) -> b)
            .ifPresent(b -> {
                b.setStatus(Booking.BookingStatus.CHECKED_OUT);
                b.setPaymentMethod(payment);
                b.setTotalAmount(total);
            });

        String guestName   = room.getCurrentGuestName();
        String checkInStr  = room.getCheckInDate() != null ? room.getCheckInDate() : "—";
        String checkOutStr = today.format(DATE_FMT);

        // Check if there is a pending advance booking for this room
        // If so, room goes back to AVAILABLE so the next guest can check in
        boolean hasNextBooking = bookingStore.getAll().stream()
            .anyMatch(b -> b.getRoomNumber() == roomNumber
                       && b.getStatus() == Booking.BookingStatus.CONFIRMED
                       && b.getCheckIn().isAfter(today));

        room.setStatus(hasNextBooking ? RoomStatus.AVAILABLE : RoomStatus.HOUSEKEEPING);
        room.setCurrentGuestName(null);
        room.setCurrentGuestPhone(null);
        room.setCheckInDate(null);
        room.setCheckOutDate(null);
        room.getExtraCharges().clear();
        room.getRoomFoodOrders().clear();
        saveToFile();

        return buildBill(guestName, roomNumber, room.getRoomType(),
                         checkInStr, checkOutStr, nights,
                         roomCharge, extraCharge, foodCharge, total, payment);
    }

    private String buildBill(String guest, int roomNum, RoomType type,
                              String checkIn, String checkOut, int nights,
                              double room, double extra,
                              double food, double total, PaymentMethod pay) {
        return String.format(
            "══════════════════════════════════════%n"
          + "       HOTEL MANAGEMENT SYSTEM        %n"
          + "           CHECKOUT INVOICE           %n"
          + "══════════════════════════════════════%n"
          + "  Guest       : %s%n"
          + "  Room #      : %d (%s)%n"
          + "  Check-In    : %s%n"
          + "  Check-Out   : %s%n"
          + "  Nights      : %d%n"
          + "──────────────────────────────────────%n"
          + "  Room Charge : ₹%,.2f%n"
          + "  Extra Charges: ₹%,.2f%n"
          + "  Food Charges : ₹%,.2f%n"
          + "──────────────────────────────────────%n"
          + "  TOTAL       : ₹%,.2f%n"
          + "  Payment     : %s%n"
          + "══════════════════════════════════════%n"
          + "    Thank you for staying with us! 🙏",
            guest, roomNum, type, checkIn, checkOut, nights,
            room, extra, food, total, pay.getDisplayName()
        );
    }

    // ══════════════════════════════════════════════════════════════════════════
    // RESTAURANT / FOOD MANAGEMENT
    // ══════════════════════════════════════════════════════════════════════════

    public String addMenuItem(String name, double price, MenuItem.Category category) {
        if (name == null || name.isBlank()) return "ERROR: Name cannot be empty.";
        if (price <= 0) return "ERROR: Price must be positive.";
        menu.add(new MenuItem(name, price, category));
        saveToFile();
        return "SUCCESS: Menu item '" + name + "' added.";
    }

    public String placeOrder(int roomNumber, HashMap<String, Integer> itemQtyMap) {
        if (roomNumber != -1) {
            Room room = findRoom(roomNumber);
            if (room == null) return "ERROR: Room #" + roomNumber + " not found.";
            if (room.getStatus() != RoomStatus.OCCUPIED)
                return "ERROR: Room #" + roomNumber + " is not occupied.";
        }

        FoodOrder order = new FoodOrder(roomNumber);
        for (Map.Entry<String, Integer> entry : itemQtyMap.entrySet()) {
            MenuItem item = findMenuItem(entry.getKey());
            if (item == null) return "ERROR: Menu item '" + entry.getKey() + "' not found.";
            if (!item.isAvailable()) return "ERROR: '" + entry.getKey() + "' is currently unavailable.";
            order.addItem(item, entry.getValue());
        }

        if (order.getItems().isEmpty()) return "ERROR: No valid items in order.";

        orderStore.add(order);

        if (roomNumber != -1) {
            Room room = findRoom(roomNumber);
            if (room != null) room.addFoodOrder(order);
        }
        saveToFile();
        return "SUCCESS: Order #" + order.getOrderId()
             + " placed! Total: ₹" + String.format("%.2f", order.getTotal());
    }

    public String updateOrderStatus(int orderId, FoodOrder.OrderStatus newStatus) {
        for (FoodOrder order : orderStore.getAll()) {
            if (order.getOrderId() == orderId) {
                order.setStatus(newStatus);
                saveToFile();
                return "SUCCESS: Order #" + orderId + " status → " + newStatus + ".";
            }
        }
        return "ERROR: Order #" + orderId + " not found.";
    }

    // ══════════════════════════════════════════════════════════════════════════
    // REPORTS & ANALYTICS (Week 8 - Collections.sort, HashMap)
    // ══════════════════════════════════════════════════════════════════════════

    /** Total revenue from all checked-out bookings */
    public double getTotalRevenue() {
        return bookingStore.getAll().stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_OUT)
            .mapToDouble(Booking::getTotalAmount)
            .sum();
    }

    /** Room occupancy rate as percentage */
    public double getOccupancyRate() {
        long total    = roomStore.size();
        if (total == 0) return 0;
        long occupied = roomStore.getAll().stream()
            .filter(r -> r.getStatus() == RoomStatus.OCCUPIED).count();
        return (occupied * 100.0) / total;
    }

    /** Most booked room type using HashMap (Week 8) */
    public Pair<RoomType, Integer> getMostBookedRoomType() {
        HashMap<RoomType, Integer> counts = new HashMap<>(); // Week 8 - HashMap
        for (Booking b : bookingStore.getAll()) {
            counts.merge(b.getRoomType(), 1, Integer::sum);
        }
        if (counts.isEmpty()) return new Pair<>(null, 0);
        // Collections.sort equivalent via stream (Week 8)
        return counts.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(e -> new Pair<>(e.getKey(), e.getValue()))
            .orElse(new Pair<>(null, 0));
    }

    /** Revenue breakdown by room type (Week 8 - HashMap) */
    public HashMap<RoomType, Double> getRevenueByRoomType() {
        HashMap<RoomType, Double> revenue = new HashMap<>();
        for (Booking b : bookingStore.getAll()) {
            if (b.getStatus() == Booking.BookingStatus.CHECKED_OUT) {
                revenue.merge(b.getRoomType(), b.getTotalAmount(), Double::sum);
            }
        }
        return revenue;
    }

    /** Booking count per month (Week 8 - HashMap, Collections) */
    public HashMap<String, Integer> getMonthlyBookings() {
        HashMap<String, Integer> monthly = new HashMap<>();
        DateTimeFormatter mFmt = DateTimeFormatter.ofPattern("MMM-yyyy");
        for (Booking b : bookingStore.getAll()) {
            String month = b.getCheckIn().format(mFmt);
            monthly.merge(month, 1, Integer::sum);
        }
        return monthly;
    }

    /** Sorted list of bookings by check-in date (Week 8 - Collections.sort) */
    public ArrayList<Booking> getSortedBookings() {
        ArrayList<Booking> list = bookingStore.getAll();
        Collections.sort(list, Comparator.comparing(Booking::getCheckIn)); // Week 8
        return list;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // AVAILABILITY CHECK
    // ══════════════════════════════════════════════════════════════════════════

    public ArrayList<Room> getAvailableRooms() {
        ArrayList<Room> available = new ArrayList<>();
        for (Room r : roomStore.getAll()) {
            if (r.getStatus() == RoomStatus.AVAILABLE) available.add(r);
        }
        return available;
    }

    public ArrayList<Room> getAvailableRoomsByType(RoomType type) {
        ArrayList<Room> filtered = new ArrayList<>();
        for (Room r : getAvailableRooms()) {
            if (r.getRoomType() == type) filtered.add(r);
        }
        return filtered;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ACCESSORS
    // ══════════════════════════════════════════════════════════════════════════

    public ArrayList<Room>      getAllRooms()     { return roomStore.getAll();    }
    public ArrayList<Booking>   getAllBookings()  { return bookingStore.getAll(); }
    public ArrayList<FoodOrder> getAllOrders()    { return orderStore.getAll();   }
    public ArrayList<MenuItem>  getMenu()         { return new ArrayList<>(menu); }

    public Room findRoom(int roomNumber) {
        return roomStore.getAll().stream()
            .filter(r -> r.getRoomNumber() == roomNumber)
            .findFirst().orElse(null);
    }

    public MenuItem findMenuItem(String name) {
        return menu.stream()
            .filter(m -> m.getName().equalsIgnoreCase(name))
            .findFirst().orElse(null);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SERIALIZATION (Week 6)
    // ══════════════════════════════════════════════════════════════════════════

    @SuppressWarnings("unchecked")
    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(DATA_FILE))) {    // Week 5 - FileOutputStream
            oos.writeObject(roomStore.getAll());
            oos.writeObject(bookingStore.getAll());
            oos.writeObject(orderStore.getAll());
            oos.writeObject(menu);
        } catch (IOException e) {
            System.err.println("[HotelService] Save failed: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(file))) {         // Week 5 - FileInputStream
            for (Room r    : (ArrayList<Room>)      ois.readObject()) roomStore.add(r);
            for (Booking b : (ArrayList<Booking>)   ois.readObject()) bookingStore.add(b);
            for (FoodOrder o:(ArrayList<FoodOrder>) ois.readObject()) orderStore.add(o);
            menu.addAll((ArrayList<MenuItem>) ois.readObject());

            // Restore static counters so IDs continue from where they left off
            bookingStore.getAll().stream()
                .mapToInt(Booking::getBookingId).max()
                .ifPresent(max -> Booking.setCounter(max + 1));
            orderStore.getAll().stream()
                .mapToInt(FoodOrder::getOrderId).max()
                .ifPresent(max -> FoodOrder.setCounter(max + 1));
        } catch (Exception e) {
            System.err.println("[HotelService] Load failed: " + e.getMessage());
        }
    }

    // ── Default seed data ────────────────────────────────────────────────────
    private void seedDefaultRooms() {
        int[][] config = {{101,0},{102,0},{103,0},{201,1},{202,1},{301,2},{302,2}};
        RoomType[] types = RoomType.values();
        for (int[] c : config) roomStore.add(new Room(c[0], types[c[1]]));
    }

    private void seedDefaultMenu() {
        menu.add(new MenuItem("Idli Sambar",     80,  MenuItem.Category.BREAKFAST));
        menu.add(new MenuItem("Masala Dosa",     120, MenuItem.Category.BREAKFAST));
        menu.add(new MenuItem("Poha",            60,  MenuItem.Category.BREAKFAST));
        menu.add(new MenuItem("Paneer Butter Masala", 280, MenuItem.Category.LUNCH));
        menu.add(new MenuItem("Dal Tadka",       180, MenuItem.Category.LUNCH));
        menu.add(new MenuItem("Veg Biryani",     250, MenuItem.Category.DINNER));
        menu.add(new MenuItem("Chicken Biryani", 320, MenuItem.Category.DINNER));
        menu.add(new MenuItem("Samosa",          40,  MenuItem.Category.SNACKS));
        menu.add(new MenuItem("Cold Coffee",     120, MenuItem.Category.BEVERAGES));
        menu.add(new MenuItem("Lassi",           80,  MenuItem.Category.BEVERAGES));
    }
}
