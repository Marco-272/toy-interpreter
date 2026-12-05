package interpreter.model.adt;
import interpreter.exceptions.ADTException;
import interpreter.model.adt.IDictionary;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K,V> implements IDictionary<K,V>{
    private final Map<K,V> dictionary = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        return dictionary.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!isDefined(key)) {
            throw new ADTException("Key " + key + " is not defined.");
        }
        return dictionary.get(key);
    }
    @Override
    public synchronized void put(K key, V value) {
        dictionary.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!isDefined(key)) {
            throw new ADTException("Cannot update. Key " + key + " is not defined.");
        }
        dictionary.put(key, value);
    }

    @Override
    public synchronized String toString() {
        return dictionary.toString();
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if(!isDefined(key)) throw new ADTException("Cannot remove. Key " + key + " is not defined.");
        dictionary.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(dictionary);
    }

    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> newDict = new MyDictionary<>();
        this.dictionary.forEach((k, v) -> {
            try {
                newDict.put(k, v);
            } catch (Exception ignored) {}
        });
        return newDict;
    }
}


