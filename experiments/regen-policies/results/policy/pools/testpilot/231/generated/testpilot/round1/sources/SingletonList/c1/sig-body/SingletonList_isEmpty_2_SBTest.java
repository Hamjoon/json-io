package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SingletonList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a fresh SingletonList – it should be empty.
        SingletonList<Object> list = new SingletonList<>();
        assertTrue("A newly created SingletonList must be empty", list.isEmpty());

        // Use reflection to inject a non‑UNINITIALIZED element.
        // The field name is "element" as shown in the source comment.
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(list, new Object());   // any non‑null, non‑UNINITIALIZED value

        // Now the list should report not empty.
        assertFalse("SingletonList should report not empty after element is set", list.isEmpty());
    }
}
