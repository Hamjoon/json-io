package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBDTest {

    @Test
    public void testIsPrimitive() {
        // According to the current implementation, only wrapper classes are considered primitive.
        // Primitive class literals (int.class, boolean.class, etc.) should therefore return false.

        // Primitive class literals – expected false
        assertFalse("int.class should not be considered primitive by this utility", Primitives.isPrimitive(int.class));
        assertFalse("boolean.class should not be considered primitive by this utility", Primitives.isPrimitive(boolean.class));
        assertFalse("double.class should not be considered primitive by this utility", Primitives.isPrimitive(double.class));
        assertFalse("char.class should not be considered primitive by this utility", Primitives.isPrimitive(char.class));
        assertFalse("void.class should not be considered primitive by this utility", Primitives.isPrimitive(void.class));

        // Wrapper classes – expected true
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Void.class));

        // Non‑primitive types must return false
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(int[].class));
        assertFalse(Primitives.isPrimitive(java.util.List.class));

        // Null argument – the method is expected to throw a NullPointerException.
        try {
            Primitives.isPrimitive(null);
            fail("Calling isPrimitive(null) should throw NullPointerException");
        } catch (NullPointerException ignored) {
            // Expected behaviour
        }
    }
}
