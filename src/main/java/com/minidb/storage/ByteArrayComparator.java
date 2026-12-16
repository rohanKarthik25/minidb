package com.minidb.storage;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Compares byte arrays as unsigned bytes in lexicographical order.
 * A shorter array that is a prefix of a longer array sorts first.
 */
public final class ByteArrayComparator implements Comparator<byte[]> {

    public static final ByteArrayComparator INSTANCE = new ByteArrayComparator();

    private ByteArrayComparator() {
    }

    @Override
    public int compare(byte[] a, byte[] b) {
        return Arrays.compareUnsigned(a, b);
    }
}