package by.matusevich.find.human.HomeWork_1.api;

import java.util.LinkedList;

public class SimpelHashMap<K,V> {
    private static class Entry<K,V>{
        K key;
        V value;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }
    private LinkedList<Entry<K,V>>[] buckets;
    private int size = 0;
    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public SimpelHashMap() {
        buckets = new LinkedList[DEFAULT_CAPACITY];
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = new LinkedList<>();
        }
    }
    private int getBucketIndex(K key) {
        if (key == null) return 0;
        return Math.abs(key.hashCode() % buckets.length);
    }

    public void put(K key, V value) {
        int index = getBucketIndex(key);
        LinkedList<Entry<K,V>> bucket = buckets[index];
        for (Entry<K,V> entry : bucket) {
            if (equals(key, entry.key)){
                entry.value = value;
                return ;
            }
        }
        bucket.add((new Entry<>(key, value)));
        size++;
        if ((double) size / buckets.length > LOAD_FACTOR) {
            resize();
        }
    }
    public V get(K key) {
        int index = getBucketIndex(key);
        LinkedList<Entry<K,V>> bucket = buckets[index];
        for (Entry<K,V> entry : bucket) {
            if (equals(key, entry.key)){
            return entry.value;
            }
        }
        return null;
    }
    public V remove(K key) {
        int index = getBucketIndex(key);
        LinkedList<Entry<K, V>> bucket = buckets[index];
        for (Entry<K, V> entry : bucket) {
            if (equals(key, entry.key)) {
                bucket.remove(entry);
                size--;
                return entry.value;
            }
        }
        return null;
    }
   private boolean equals(K key1, K key2) {
        if (key1 == null) return key2 == null;
        return key1.equals(key2);
   }
   @SuppressWarnings("unchecked")
    private void resize() {
        LinkedList<Entry<K, V>>[] oldBuckets = buckets;
        buckets = new LinkedList[oldBuckets.length * 2];
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = new LinkedList<>();
        }
        size = 0;
        for (LinkedList<Entry<K, V>> bucket : oldBuckets) {
            for (Entry<K, V> entry : bucket) {
                put(entry.key, entry.value);
            }
        }
   }

   public int size() {
        return size;
   }
   public boolean isEmpty() {
        return size == 0;
    }
   public boolean containsKey(K key) {
        return get(key) != null;
   }
   public void clear() {
        for (LinkedList<Entry<K, V>> bucket : buckets) {
            bucket.clear();
        }
        size = 0;
   }
}
