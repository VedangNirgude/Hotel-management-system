package com.hotel;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * DataStore.java
 * Generic class (Week 7 - Generic Classes, Bounded Types, Generic Methods).
 * Used as a type-safe container for any Serializable hotel data.
 */
public class DataStore<T extends java.io.Serializable> {

    private final ArrayList<T> data = new ArrayList<>();

    // Generic method to add (Week 7 - Generic Methods)
    public void add(T item) {
        data.add(item);
    }

    public void remove(T item) {
        data.remove(item);
    }

    public ArrayList<T> getAll() {
        return new ArrayList<>(data);
    }

    public int size() {
        return data.size();
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    // Iterator usage (Week 8 - Iterator)
    public Iterator<T> iterator() {
        return data.iterator();
    }

    // Bounded generic method - works only with Comparable types (Week 7 - Bounded Types)
    public static <T extends Comparable<T>> T findMax(ArrayList<T> list) {
        if (list == null || list.isEmpty()) return null;
        T max = list.get(0);
        for (T item : list) {
            if (item.compareTo(max) > 0) max = item;
        }
        return max;
    }
}
