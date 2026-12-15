package com.minidb.storage;

import java.util.List;
import java.util.Optional;
import com.minidb.storage.model.KVEntry;

/**
 * Interface for a byte-array key-value store supporting point operations and range scans.
 *
 * <p>Unless specified otherwise by an implementation, keys are ordered lexicographically
 * as unsigned bytes ({@link Arrays#compareUnsigned(byte[], byte[])}).
 *
 * <p><strong>Thread safety:</strong> Implementations are not thread-safe unless
 * explicitly documented otherwise.
 */
public interface KVStore extends AutoCloseable {

    /**
     * Inserts or overwrites the value associated with {@code key}.
     *
     * <p>If an entry for {@code key} already exists, its value is replaced with
     * {@code value} without increasing {@link #size()}.
     *
     * @param key   non-null, non-empty key bytes
     * @param value non-null value bytes (empty byte arrays are permitted)
     * @throws NullPointerException     if {@code key} or {@code value} is {@code null}
     * @throws IllegalArgumentException if {@code key} is empty (length 0)
     */
    void put(byte[] key, byte[] value);

    /**
     * Retrieves the value associated with {@code key}.
     *
     * @param key non-null, non-empty key bytes
     * @return an {@link Optional} containing the value if present, or
     *         {@link Optional#empty()} if no entry exists for {@code key}
     * @throws NullPointerException     if {@code key} is {@code null}
     * @throws IllegalArgumentException if {@code key} is empty (length 0)
     */
    Optional<byte[]> get(byte[] key);

    /**
     * Deletes the entry for {@code key} if present.
     *
     * @param key non-null, non-empty key bytes
     * @return {@code true} if an entry existed and was removed, or {@code false}
     *         if no entry was found for {@code key}
     * @throws NullPointerException     if {@code key} is {@code null}
     * @throws IllegalArgumentException if {@code key} is empty (length 0)
     */
    boolean delete(byte[] key);

    /**
     * Scans entries in ascending key order within the half-open range
     * {@code [startInclusive, endExclusive)}.
     *
     * <p>If {@code startInclusive} is {@code null}, the scan starts from the smallest
     * key in the store. If {@code endExclusive} is {@code null}, the scan continues
     * through the largest key in the store. When both bounds are non-null and
     * {@code startInclusive >= endExclusive}, an empty list is returned.
     *
     * @param startInclusive inclusive lower key bound, or {@code null} for unbounded start
     * @param endExclusive   exclusive upper key bound, or {@code null} for unbounded end
     * @return a {@link List} of matching {@link KVEntry} items ordered by key
     */
    List<KVEntry> scan(byte[] startInclusive, byte[] endExclusive);

    /**
     * Returns the number of key-value entries currently in the store.
     *
     * @return current entry count
     */
    int size();

    /**
     * Closes this store and releases any underlying resources.
     *
     * <p>Declared without a checked exception so callers can use try-with-resources
     * cleanly without catching {@link Exception}.
     */
    @Override
    void close();
}