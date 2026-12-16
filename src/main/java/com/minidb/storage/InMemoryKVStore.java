package com.minidb.storage;

import com.minidb.storage.model.KVEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/** In-memory, sorted key-value store. Not thread-safe. */
public class InMemoryKVStore implements KVStore {

    private final TreeMap<byte[], byte[]> map = new TreeMap<>(ByteArrayComparator.INSTANCE);
    private boolean closed = false;

    private void ensureOpen() {
        if (closed) {
            throw new IllegalStateException("store is closed");
        }
    }

    private static void requireValidKey(byte[] key) {
        Objects.requireNonNull(key, "key must not be null");
        if (key.length == 0) {
            throw new IllegalArgumentException("key must not be empty");
        }
    }

    @Override
    public void put(byte[] key, byte[] value) {
        ensureOpen();
        requireValidKey(key);
        Objects.requireNonNull(value, "value must not be null");
        map.put(key.clone(), value.clone());
    }

    @Override
    public Optional<byte[]> get(byte[] key) {
        ensureOpen();
        requireValidKey(key);
        byte[] existing = map.get(key);
        if (existing == null) {
            return Optional.empty();
        }
        return Optional.of(existing.clone());
    }

    @Override
    public boolean delete(byte[] key) {
        ensureOpen();
        requireValidKey(key);
        return map.remove(key) != null;
    }

    @Override
    public List<KVEntry> scan(byte[] startKey, byte[] endKey) {
        ensureOpen();
        if (startKey != null && endKey != null
                && ByteArrayComparator.INSTANCE.compare(startKey, endKey) >= 0) {
            return List.of();
        }

        NavigableMap<byte[], byte[]> subMap;
        if (startKey == null && endKey == null) {
            subMap = map;
        } else if (startKey == null) {
            subMap = map.headMap(endKey, false);
        } else if (endKey == null) {
            subMap = map.tailMap(startKey, true);
        } else {
            subMap = map.subMap(startKey, true, endKey, false);
        }

        List<KVEntry> result = new ArrayList<>();
        for (Map.Entry<byte[], byte[]> entry : subMap.entrySet()) {
            result.add(new KVEntry(entry.getKey().clone(), entry.getValue().clone()));
        }
        return result;
    }

    @Override
    public int size() {
        ensureOpen();
        return map.size();
    }

    @Override
    public void close() {
        closed = true;
    }
}
