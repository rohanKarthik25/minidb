package com.minidb.storage.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class KVEntryTest {

    private static byte[] b(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void equalContentsAreEqualWithSameHashCode() {
        KVEntry first = new KVEntry(b("user:1"), b("Rohan"));
        KVEntry second = new KVEntry(b("user:1"), b("Rohan"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void differentContentsAreNotEqual() {
        KVEntry base = new KVEntry(b("user:1"), b("Rohan"));

        assertNotEquals(base, new KVEntry(b("user:2"), b("Rohan")));
        assertNotEquals(base, new KVEntry(b("user:1"), b("Arun")));
    }

    @Test
    void nullKeyOrValueThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new KVEntry(null, b("v")));
        assertThrows(NullPointerException.class, () -> new KVEntry(b("k"), null));
    }

    @Test
    void emptyKeyThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new KVEntry(new byte[0], b("v")));
    }
}