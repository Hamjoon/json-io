package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBDTest {

    @Test
    public void testIsNativeJsonType() {
        // Types that are recognised as native JSON types by the current implementation
        Class<?>[] nativeTypes = new Class<?>[]{
                // primitive types that the library treats as JSON primitives
                boolean.class, int.class, long.class,
                float.class, double.class,
                // wrapper classes
                Boolean.class, Integer.class, Long.class,
                Float.class, Double.class,
                // JSON‑compatible reference types
                String.class
        };

        // Types that are NOT recognised as native JSON types
        Class<?>[] nonNativeTypes = new Class<?>[]{
                byte.class,
                short.class,
                char.class,
                Character.class,
                Object.class,
                java.util.Date.class,
                java.math.BigDecimal.class,
                java.math.BigInteger.class,
                java.util.List.class,
                void.class,
                Void.class
        };

        // Verify positive cases
        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Verify negative cases
        for (Class<?> c : nonNativeTypes) {
            assertFalse("Did NOT expect native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
