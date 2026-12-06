package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.lang.reflect.Field;

public class SingletonList_hashCode_25_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a SingletonList using the no‑arg constructor.
        // The internal element should be the UNINITIALIZED sentinel,
        // therefore hashCode() must return 1.
        SingletonList list = new SingletonList();
        assertEquals("hashCode should be 1 when element is UNINITIALIZED", 1, list.hashCode());

        // Replace the internal element with a concrete value via reflection.
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(list, "testValue");

        // Expected hash code is the hash of a single‑element array containing the new value.
        int expected = Arrays.hashCode(new Object[]{"testValue"});
        assertEquals("hashCode should match Arrays.hashCode for the stored element", expected, list.hashCode());
    }
}
