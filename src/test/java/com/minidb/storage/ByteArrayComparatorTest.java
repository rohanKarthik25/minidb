package com.minidb.storage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ByteArrayComparatorTest {

    private final ByteArrayComparator comparator = ByteArrayComparator.INSTANCE;

    @Test
    void equalArraysCompareAsZero() {
        assertEquals(0, comparator.compare(new byte[]{}, new byte[]{}));
        assertEquals(0, comparator.compare(new byte[]{1, 2, 3}, new byte[]{1, 2, 3}));
        assertEquals(0, comparator.compare(new byte[]{(byte) 0x80, 0x7F}, new byte[]{(byte) 0x80, 0x7F}));
    }

    @Test
    void smallerUnsignedByteSortsBeforeLargerUnsignedByte() {
        assertTrue(comparator.compare(new byte[]{0x01}, new byte[]{0x02}) < 0);
        assertTrue(comparator.compare(new byte[]{0x02}, new byte[]{0x01}) > 0);
    }

    @Test
    void unsignedBoundarySortsBeforeHighBitByte() {
        assertTrue(comparator.compare(new byte[]{0x7F}, new byte[]{(byte) 0x80}) < 0);
        assertTrue(comparator.compare(new byte[]{(byte) 0x80}, new byte[]{0x7F}) > 0);
    }

    @Test
    void prefixSortsBeforeLongerArray() {
        assertTrue(comparator.compare(new byte[]{1, 2}, new byte[]{1, 2, 3}) < 0);
        assertTrue(comparator.compare(new byte[]{1, 2, 3}, new byte[]{1, 2}) > 0);
    }

    @Test
    void emptyArraySortsBeforeNonEmptyArray() {
        assertTrue(comparator.compare(new byte[]{}, new byte[]{0x00}) < 0);
        assertTrue(comparator.compare(new byte[]{}, new byte[]{(byte) 0xFF}) < 0);
        assertTrue(comparator.compare(new byte[]{0x00}, new byte[]{}) > 0);
    }
}