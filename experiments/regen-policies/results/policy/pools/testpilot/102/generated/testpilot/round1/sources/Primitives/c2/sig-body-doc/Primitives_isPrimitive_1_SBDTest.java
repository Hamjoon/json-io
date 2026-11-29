package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBDTest {

    @Test
    public void testIsPrimitive() {
        // primitive types
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(double.class));

        // wrapper classes (treated as primitives by the method)
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Double.class));

        // non‑primitive types
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(int[].class));

        // null argument should result in NullPointerException
        try {
            Primitives.isPrimitive(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
