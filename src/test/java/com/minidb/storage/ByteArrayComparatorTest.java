package com.minidb.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ByteArrayComparatorTest {

    private final ByteArrayComparator cmp = ByteArrayComparator.INSTANCE;

    @Test
    void equalArraysCompareAsZero() {
        assertEquals(0, cmp.compare(new byte[] {1, 2}, new byte[] {1, 2}));
    }

    @Test
    void smallerByteSortsFirst() {
        assertTrue(cmp.compare(new byte[] {0x01}, new byte[] {0x02}) < 0);
        assertTrue(cmp.compare(new byte[] {0x02}, new byte[] {0x01}) > 0);
    }

    @Test
    void bytesAreComparedAsUnsigned() {
        // 0x80 is -128 as a signed byte but 128 unsigned, so it must sort AFTER 0x7F.
        assertTrue(cmp.compare(new byte[] {0x7F}, new byte[] {(byte) 0x80}) < 0);
    }

    @Test
    void prefixSortsBeforeLongerArray() {
        assertTrue(cmp.compare(new byte[] {1, 2}, new byte[] {1, 2, 3}) < 0);
    }

    @Test
    void emptyArraySortsBeforeNonEmpty() {
        assertTrue(cmp.compare(new byte[0], new byte[] {0x00}) < 0);
    }
}