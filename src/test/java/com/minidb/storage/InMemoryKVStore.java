package com.minidb.storage;

import com.minidb.storage.model.KVEntry;
import java.util.List;
import java.util.Optional;

public class InMemoryKVStore implements KVStore {

    @Override
    public void put(byte[] key, byte[] value) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public Optional<byte[]> get(byte[] key) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public boolean delete(byte[] key) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public List<KVEntry> scan(byte[] startInclusive, byte[] endExclusive) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public int size() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void close() {
        // intentionally a no-op for now
    }
}