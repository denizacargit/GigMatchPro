// Custom HashMap implementation to get to values in O(1)

import java.util.ArrayList;
import java.util.LinkedList;

public class HashMap<K, V> {

    private static final int DEFAULT_CAPACITY = 64;
    private static final double LOAD_FACTOR = 0.75;

    private LinkedList<Entry<K, V>>[] table;
    private int capacity;
    private int size;

    // We need to define this extra class for the key-value pairing
    public static class Entry<K, V> {
        final K key;
        V value;

        Entry(K k, V v) {
            this.key = k;
            this.value = v;
        }
    }


    // Main constructor
    public HashMap() {
        this.table = new LinkedList[DEFAULT_CAPACITY];
        this.size = 0;
        this.capacity = (int) (DEFAULT_CAPACITY * LOAD_FACTOR);
    }

    private int indexFor(K key, int length) {
        int hashCode = key.hashCode();    // assigning the hash code to the key (as we can't work with String in this case)
        int index = hashCode % length;
        if (index < 0) index += length;
        return index;
    }

    // Returning the index according to the table size (We need this method since the table will need rehashing in the process so the table size will be changed)
    private int indexFor(K key) {
        return indexFor(key, table.length);
    }

    // Rehashing
    private void resizeIfNeeded() {
        if (size <= capacity) return;

        LinkedList<Entry<K, V>>[] old = table;
        int newCap = old.length * 2;
        table = new LinkedList[newCap];
        capacity = (int) (newCap * LOAD_FACTOR);
        size = 0;

        for (LinkedList<Entry<K, V>> bucket : old) {
            if (bucket == null) continue;
            for (Entry<K, V> e : bucket) {
                newEntryPut(e.key, e.value);
            }
        }
    }


    // Putting the new key - value pair to the table
    private void newEntryPut(K key, V value) {
        int keyIndex = indexFor(key);
        if (table[keyIndex] == null) {
            table[keyIndex] = new LinkedList<>();
        }

        LinkedList<Entry<K, V>> bucket = table[keyIndex];
        for (Entry<K, V> e : bucket) {
            if (e.key.equals(key)) {
                e.value = value;
                return;
            }
        }

        bucket.addFirst(new Entry<>(key, value));
        size++;
    }


    // How to put the new keys
    public void put(K key, V value) {
        newEntryPut(key, value);
        resizeIfNeeded();
    }

    // Removing the key's value
    public void remove(K key) {
        if (key == null) return;

        int idx = indexFor(key);
        LinkedList<Entry<K, V>> bucket = table[idx];
        if (bucket == null) return;

        Entry<K, V> toRemove = null;
        for (Entry<K, V> e : bucket) {
            if (e.key.equals(key)) {
                toRemove = e;
                break;
            }
        }

        if (toRemove != null) {
            bucket.remove(toRemove);
            size--;
        }
    }

    // Get the value of the key
    public V getValue(K key) {
        if (key == null) return null;

        int indexKey = indexFor(key);
        LinkedList<Entry<K, V>> bucket = table[indexKey];
        if (bucket == null) return null;

        for (Entry<K, V> e : bucket) {
            if (e.key.equals(key)) {
                return e.value;
            }
        }
        return null;
    }

    public int getSize() {
        return size;
    }


    public boolean containsKey(K key) {
        if (key == null) return false;

        int idx = indexFor(key);
        LinkedList<Entry<K, V>> bucket = table[idx];
        if (bucket == null) return false;

        for (Entry<K, V> e : bucket) {
            if (e.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    // Getting the keys in an arraylist
    public ArrayList<K> keys() {
        ArrayList<K> keys = new ArrayList<>(size);
        for (LinkedList<Entry<K, V>> bucket : table) {
            if (bucket == null) continue;
            for (Entry<K, V> e : bucket) {
                keys.add(e.key);
            }
        }
        return keys;
    }

    // Getting the values in an arraylist
    public ArrayList<V> values() {
        ArrayList<V> result = new ArrayList<>(size);
        for (LinkedList<Entry<K, V>> bucket : table) {
            if (bucket == null) continue;
            for (Entry<K, V> e : bucket) {
                result.add(e.value);
            }
        }
        return result;
    }

}
