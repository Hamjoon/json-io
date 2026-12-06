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
        // List.hashCode() is defined as: int hash = 1; for (E e : list) hash = 31*hash + (e==null ? 0 : e.hashCode());
        int expectedHash = 31 + element.hashCode(); // 31*1 + element.hashCode()
        assertEquals("Hash code for singleton list with non‑null element is incorrect",
                     expectedHash, list.hashCode());

        // Test with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // When the sole element is null the loop adds 0, leaving the initial hash value of 1.
        int expectedNullHash = 1; // 31*1 + 0 = 1
        assertEquals("Hash code for singleton list with null element should be 1",
                     expectedNullHash, nullList.hashCode());

        // Ensure two lists with equal elements have equal hash codes
        SingletonList<String> anotherList = new SingletonList<>(new String("testElement"));
        assertEquals("Two singleton lists with equal elements must have the same hash code",
                     list.hashCode(), anotherList.hashCode());
    }
}
