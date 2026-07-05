package com.hotel;

/**
 * Pair.java
 * Generic Pair class (Week 7 - Generic Pair Class).
 * Used in analytics to return key-value pairs like (RoomType → count).
 */
public class Pair<K, V> {

    private K key;
    private V value;

    // Generic Constructor (Week 7)
    public Pair(K key, V value) {
        this.key   = key;
        this.value = value;
    }

    public K getKey()   { return key;   }
    public V getValue() { return value; }

    public void setKey(K key)     { this.key   = key;   }
    public void setValue(V value) { this.value = value; }

    @Override
    public String toString() {
        return key + " → " + value;
    }
}
