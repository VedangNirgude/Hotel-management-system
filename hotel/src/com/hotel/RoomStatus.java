package com.hotel;

/**
 * RoomStatus.java
 * Tracks the current state of a room (Week 2 - Enumeration)
 */
public enum RoomStatus {
    AVAILABLE("Available"),
    OCCUPIED("Occupied"),
    UNDER_MAINTENANCE("Under Maintenance"),
    HOUSEKEEPING("Housekeeping");

    private final String displayName;

    RoomStatus(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }
}
