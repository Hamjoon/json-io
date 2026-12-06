package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * Tests for {@link SingletonList#contains(Object)}.
 */
public class SingletonList_contains_3_SBTest {

    @Test
    public void testContains() {
        // Normal (initialized) singleton list – should report true for the stored element
        SingletonList<String> list = new SingletonList<>("hello");
        assertTrue("contains should return true for the stored element", list.contains("hello"));

        // Should return false for a different element
        assertFalse("contains should return false for a different element", list.contains("world"));

        // Should return false for null (the stored element is non‑null)
        assertFalse("contains should return false for null argument", list.contains(null));

        // Attempt to exercise the un‑initialized state, if a no‑arg constructor exists.
        // The default constructor (if present) leaves the internal element as UNINITIALIZED.
        try {
            Constructor<SingletonList> ctor = SingletonList.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            SingletonList<Object> empty = ctor.newInstance();
            assertFalse("contains should return false when the list is un‑initialized", empty.contains("anything"));
            assertFalse("contains should return false for null when un‑initialized", empty.contains(null));
        } catch (NoSuchMethodException ignored) {
            // No default constructor – the un‑initialized path cannot be exercised directly.
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            fail("Unexpected exception while creating un‑initialized SingletonList: " + e);
        }
    }
}
