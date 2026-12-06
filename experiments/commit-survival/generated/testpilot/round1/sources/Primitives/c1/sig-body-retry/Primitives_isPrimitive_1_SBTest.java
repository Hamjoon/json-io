package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types should be reported as primitive
        Class<?>[] primitiveClasses = {
                boolean.class, byte.class, char.class, short.class,
                int.class, long.class, float.class, double.class, void.class
        };
        for (Class<?> c : primitiveClasses) {
            assertTrue("Primitive class " + c + " should be recognized as primitive", Primitives.isPrimitive(c));
        }

        // Wrapper types should also be reported as primitive (Void is NOT considered a primitive wrapper)
        Class<?>[] wrapperClasses = {
                Boolean.class, Byte.class, Character.class, Short.class,
                Integer.class, Long.class, Float.class, Double.class
        };
        for (Class<?> c : wrapperClasses) {
            assertTrue("Wrapper class " + c + " should be recognized as primitive", Primitives.isPrimitive(c));
        }

        // Non‑primitive, non‑wrapper types must be reported as not primitive
        Class<?>[] nonPrimitive = {
                String.class, Object.class, Number.class,
                int[].class, java.util.Date.class
        };
        for (Class<?> c : nonPrimitive) {
            assertFalse("Non‑primitive class " + c + " should NOT be recognized as primitive", Primitives.isPrimitive(c));
        }
    }
}
