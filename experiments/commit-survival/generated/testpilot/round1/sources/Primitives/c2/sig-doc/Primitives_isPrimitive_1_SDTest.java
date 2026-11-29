package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types and their wrapper equivalents – should be reported as primitive
        Class<?>[] primitiveClasses = {
                int.class, Integer.class,
                boolean.class, Boolean.class,
                double.class, Double.class,
                char.class, Character.class,
                byte.class, Byte.class,
                short.class, Short.class,
                long.class, Long.class,
                float.class, Float.class
        };

        for (Class<?> c : primitiveClasses) {
            assertTrue("Expected primitive for " + c.getName(), Primitives.isPrimitive(c));
        }

        // Non‑primitive types – should be reported as not primitive
        Class<?>[] nonPrimitiveClasses = {
                String.class,
                Object.class,
                Void.class,          // wrapper for void, not a primitive
                Primitives.class    // the utility class itself
        };

        for (Class<?> c : nonPrimitiveClasses) {
            assertFalse("Expected non‑primitive for " + c.getName(), Primitives.isPrimitive(c));
        }
    }
}
