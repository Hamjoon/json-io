package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_hashCode_25_STest {

    @Test
    public void testHashCode() {
        // Test with a non‑null element
        SingletonList<Integer> list = new SingletonList<>(5);
        int expected = 31 + Integer.valueOf(5).hashCode(); // List hashCode contract: 31*1 + elementHash
        assertEquals("Hash code for SingletonList with element 5 should follow List contract", expected, list.hashCode());

        // Test with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        int expectedNull = 31; // element hash is 0, so 31*1 + 0
        assertEquals("Hash code for SingletonList with null element should be 31", expectedNull, nullList.hashCode());
    }
}
