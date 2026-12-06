package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonList#isEmpty()}.
 */
public class SingletonList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a fresh list – it should be empty.
        SingletonList<Object> list = new SingletonList<>();
        assertTrue("Newly created SingletonList must be empty", list.isEmpty());

        // Use reflection to inject a non‑UNINITIALIZED element.
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(list, "some value");
        assertFalse("SingletonList with a real element must not be empty", list.isEmpty());

        // Restore the internal element to the sentinel UNINITIALIZED value.
        Field uninitializedField = SingletonList.class.getDeclaredField("UNINITIALIZED");
        uninitializedField.setAccessible(true);
        Object uninitialized = uninitializedField.get(null);
        elementField.set(list, uninitialized);
        assertTrue("SingletonList after resetting to UNINITIALIZED must be empty again", list.isEmpty());
    }
}
