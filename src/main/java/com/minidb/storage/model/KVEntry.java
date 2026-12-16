package com.minidb.storage.model;

import java.util.Arrays;
import java.util.Objects;

/**
 * Immutable key-value pair returned by range scans over a {@code KVStore}.
 *
 * <p>Defensive-copy policy: this record does not copy {@code key} or {@code value}
 * arrays on construction or access to avoid extra allocation during scans. Callers
 * should treat returned byte arrays as read-only.
 *
 * @param key   non-null, non-empty key bytes
 * @param value non-null value bytes (may be empty)
 */
public record KVEntry(byte[] key, byte[] value) {

    public KVEntry {
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(value, "value must not be null");

         if (key.length == 0) {
        throw new IllegalArgumentException("key must not be empty");
    }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof KVEntry other)) {
            return false;
        }
        return Arrays.equals(key, other.key) && Arrays.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(key);
        result = 31 * result + Arrays.hashCode(value);
        return result;
    }

    @Override
    public String toString() {
        return "KVEntry[key=" + Arrays.toString(key) + ", value=" + Arrays.toString(value) + "]";
    }
}