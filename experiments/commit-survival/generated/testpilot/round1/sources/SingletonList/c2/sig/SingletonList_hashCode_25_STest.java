package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_hashCode_25_STest {

    @Test
    public void testHashCode() {
        // Test with a non‑null element – hashCode should be the element's hashCode
        String element = "testElement";
        SingletonList<String> list = new SingletonList<>(element);
        assertEquals("Hash code should match the element's hash code", element.hashCode(), list.hashCode());

        // Test with a null element – per List contract the hash code should be 0
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertEquals("Hash code of a singleton list containing null should be 0", 0, nullList.hashCode());
    }
}
