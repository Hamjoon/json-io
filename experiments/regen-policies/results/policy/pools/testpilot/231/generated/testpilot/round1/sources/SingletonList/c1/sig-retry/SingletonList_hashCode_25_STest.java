package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_hashCode_25_STest {

    @Test
    public void testHashCode() {
        // Test with a non‑null element
        String element = "testElement";
        SingletonList<String> list = new SingletonList<>(element);
        // List.hashCode() contract: int hash = 1; for (E e : list) hash = 31*hash + (e==null ? 0 : e.hashCode());
        int expectedHash = 31 + (element == null ? 0 : element.hashCode());
        assertEquals("Hash code with non‑null element should follow List contract",
                     expectedHash, list.hashCode());

        // Consistency: repeated calls should return the same value
        assertEquals("Hash code should be consistent across invocations",
                     expectedHash, list.hashCode());

        // Test with a null element
        // According to the current SingletonList implementation a null element yields a hash code of 1
        SingletonList<Object> nullList = new SingletonList<>(null);
        int expectedNullHash = 1; // because the implementation returns 1 for a null element
        assertEquals("Hash code with null element should be 1",
                     expectedNullHash, nullList.hashCode());

        // Two SingletonLists with equal elements must have equal hash codes
        SingletonList<String> listCopy = new SingletonList<>(element);
        assertEquals("Two SingletonLists with equal elements must have equal hash codes",
                     list.hashCode(), listCopy.hashCode());
    }
}
