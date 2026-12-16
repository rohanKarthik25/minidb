package com.minidb.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.minidb.storage.model.KVEntry;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryKVStoreTest {

    private KVStore store;

    // A fresh, empty store for every test, so tests never affect each other.
    @BeforeEach
    void setUp() {
        store = new InMemoryKVStore();
    }

    @AfterEach
    void tearDown() {
        store.close();
    }

    // ---------- helpers ----------

    /** String -> UTF-8 bytes. */
    private static byte[] b(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    /** UTF-8 bytes -> String. */
    private static String str(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /** Extracts the keys of scan results as Strings, so you can assert on List.of("a", "b"). */
    private static List<String> keysOf(List<KVEntry> entries) {
        List<String> keys = new ArrayList<>();
        for (KVEntry entry : entries) {
            keys.add(str(entry.key()));
        }
        return keys;
    }

    /** Puts each key into the store, using the key itself as the value. */
    private void putKeys(String... keys) {
        for (String key : keys) {
            store.put(b(key), b(key));
        }
    }

    /** Asserts that the store holds exactly this value for this key. */
    private void assertValue(String key, String expectedValue) {
        assertTrue(store.get(b(key)).isPresent(), "expected key to be present: " + key);
        assertArrayEquals(b(expectedValue), store.get(b(key)).get());
    }

    // ---------- example tests (shows the pattern) ----------

    @Test
    void putThenGetReturnsSameBytes() {
        store.put(b("name"), b("rohan"));

        assertValue("name", "rohan");
        assertEquals(1, store.size());
    }

    @Test
    void scanReturnsKeysInSortedOrder() {
        putKeys("c", "a", "b");

        assertEquals(List.of("a", "b", "c"), keysOf(store.scan(null, null)));
    }
        // ---------- basic operations ----------

    @Test
    void overwritingReturnsNewestValue() {
        store.put(b("k"), b("v1"));
        store.put(b("k"), b("v2"));

        assertValue("k", "v2");
    }

    @Test
    void overwritingDoesNotIncreaseSize() {
        store.put(b("k"), b("v1"));
        store.put(b("k"), b("v2"));

        assertEquals(1, store.size());
    }

    @Test
    void getReturnsEmptyForMissingKey() {
        assertTrue(store.get(b("missing")).isEmpty());
    }

    @Test
    void deleteExistingKeyReturnsTrueAndRemovesIt() {
        store.put(b("k"), b("v"));

        assertTrue(store.delete(b("k")));
        assertTrue(store.get(b("k")).isEmpty());
        assertEquals(0, store.size());
    }

    @Test
    void deleteMissingKeyReturnsFalse() {
        assertFalse(store.delete(b("missing")));
    }

    @Test
    void emptyValueIsAcceptedAndReadable() {
        store.put(b("k"), new byte[0]);

        assertTrue(store.get(b("k")).isPresent());
        assertArrayEquals(new byte[0], store.get(b("k")).get());
    }

    // ---------- input validation ----------

    @Test
    void nullKeyOrValueThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> store.put(null, b("v")));
        assertThrows(NullPointerException.class, () -> store.put(b("k"), null));
        assertThrows(NullPointerException.class, () -> store.get(null));
        assertThrows(NullPointerException.class, () -> store.delete(null));
    }

    @Test
    void emptyKeyThrowsIllegalArgumentException() {
        byte[] empty = new byte[0];

        assertThrows(IllegalArgumentException.class, () -> store.put(empty, b("v")));
        assertThrows(IllegalArgumentException.class, () -> store.get(empty));
        assertThrows(IllegalArgumentException.class, () -> store.delete(empty));
    }

    // ---------- scan ----------

    @Test
    void scanStartIsInclusiveAndEndIsExclusive() {
        putKeys("a", "b", "c", "d");

        assertEquals(List.of("b", "c"), keysOf(store.scan(b("b"), b("d"))));
    }

    @Test
    void scanHandlesNullBounds() {
        putKeys("a", "b", "c");

        assertEquals(List.of("a", "b"), keysOf(store.scan(null, b("c"))));
        assertEquals(List.of("b", "c"), keysOf(store.scan(b("b"), null)));
        assertEquals(List.of("a", "b", "c"), keysOf(store.scan(null, null)));
    }

    @Test
    void scanWithStartGreaterOrEqualToEndReturnsEmptyList() {
        putKeys("a", "b", "c");

        assertTrue(store.scan(b("c"), b("c")).isEmpty());
        assertTrue(store.scan(b("c"), b("a")).isEmpty());
    }

    @Test
    void scanOnEmptyStoreReturnsEmptyList() {
        assertTrue(store.scan(null, null).isEmpty());
        assertTrue(store.scan(b("a"), b("z")).isEmpty());
    }

    @Test
    void scanAcceptsEmptyArrayBounds() {
        putKeys("a", "b");

        assertEquals(List.of("a", "b"), keysOf(store.scan(new byte[0], null)));
        assertTrue(store.scan(b("a"), new byte[0]).isEmpty());
    }

    // ---------- ordering and data ----------

    @Test
    void highBytesSortAfterLowBytes() {
        byte[] low = {0x7F};
        byte[] high = {(byte) 0x80}; // 128 unsigned, but -128 as a signed byte

        store.put(high, b("high"));
        store.put(low, b("low"));

        List<KVEntry> entries = store.scan(null, null);
        assertEquals(2, entries.size());
        assertArrayEquals(low, entries.get(0).key());
        assertArrayEquals(high, entries.get(1).key());
    }

    @Test
    void unicodeAndBinaryValuesRoundTrip() {
        byte[] textKey = b("key-தமிழ்");
        byte[] textValue = b("வணக்கம்-नमस्ते");
        byte[] binKey = {0x00, 0x01, (byte) 0xFF, 0x10};
        byte[] binValue = {(byte) 0xFE, 0x00, 0x7F, (byte) 0x81};

        store.put(textKey, textValue);
        store.put(binKey, binValue);

        assertArrayEquals(textValue, store.get(textKey).get());
        assertArrayEquals(binValue, store.get(binKey).get());
    }

    @Test
    void hundredThousandInsertsGiveSizeHundredThousand() {
        for (int i = 0; i < 100_000; i++) {
            store.put(b("key-" + i), b("val-" + i));
        }

        assertEquals(100_000, store.size());
    }

    // ---------- safety ----------

    @Test
    void mutatingArraysAfterPutDoesNotAffectStore() {
        byte[] key = b("key");
        byte[] value = b("initial");

        store.put(key, value);
        key[0] = 'X';
        value[0] = 'X';

        assertValue("key", "initial");
    }

    @Test
    void mutatingReturnedArrayDoesNotAffectStore() {
        store.put(b("k"), b("original"));

        byte[] fetched = store.get(b("k")).get();
        fetched[0] = 'Z';

        assertValue("k", "original");
    }

    @Test
    void closeIsIdempotentAndLaterOperationsThrow() {
        store.close();
        assertDoesNotThrow(() -> store.close());

        assertThrows(IllegalStateException.class, () -> store.put(b("k"), b("v")));
        assertThrows(IllegalStateException.class, () -> store.get(b("k")));
        assertThrows(IllegalStateException.class, () -> store.delete(b("k")));
        assertThrows(IllegalStateException.class, () -> store.scan(null, null));
        assertThrows(IllegalStateException.class, () -> store.size());
    }
}