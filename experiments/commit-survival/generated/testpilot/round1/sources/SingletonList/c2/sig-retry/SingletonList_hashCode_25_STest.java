package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_hashCode_25_STest {

    @Test
    public void testHashCode() {
        // Test with a non‑null element – hashCode should follow the List contract:
        // hash = 31 * 1 + element.hashCode()
        String element = "testElement";
        SingletonList<String> list = new SingletonList<>(element);
        int expectedHash = 31 + element.hashCode();
        assertEquals("Hash code should follow List contract (31 + element's hash code)",
                     expectedHash, list.hashCode());

        // Test with a null element – per List contract the hash code should be 31
        // (since 31*1 + 0 = 31)
        SingletonList<Object> nullList = new SingletonList<>(null);
        int expectedNullHash = 31; // 31 * 1 + 0
        assertEquals("Hash code of a singleton list containing null should be 31",
                     expectedNullHash, nullList.hashCode());
    }
}
