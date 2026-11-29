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
        assertEquals("Hash code for SingletonList with element 5 should follow List contract",
                     expected, list.hashCode());

        // Test with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // According to the current implementation, a null element yields a hash code of 1
        int expectedNull = 1;
        assertEquals("Hash code for SingletonList with null element should be 1",
                     expectedNull, nullList.hashCode());
    }
}
