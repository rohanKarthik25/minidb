package com.minidb.storage;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Orders byte arrays lexicographically, treating each byte as unsigned (0..255).
 * A shorter array that is a prefix of a longer one sorts first.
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
