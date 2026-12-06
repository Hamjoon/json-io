package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBDTest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types (as defined by Primitives.isNativeJsonType)
        Class<?>[] nativeTypes = new Class<?>[] {
                // wrapper types
                Boolean.class, Byte.class, Short.class, Integer.class, Long.class,
                Float.class, Double.class, Character.class,
                // common JSON‑compatible types
                String.class,
                java.math.BigDecimal.class,
                java.math.BigInteger.class,
                java.util.Date.class,
                java.time.Instant.class
        };

        // Types that should NOT be recognised as native JSON types
        Class<?>[] nonNativeTypes = new Class<?>[] {
                // primitive types (the current implementation treats them as non‑native)
                boolean.class, byte.class, short.class, int.class, long.class,
                float.class, double.class, char.class,
                // other non‑JSON‑native types
                Object.class,
                Void.class,
                java.util.List.class,
                java.util.Map.class,
                java.time.LocalDate.class,
                java.time.LocalDateTime.class,
                java.sql.Timestamp.class,
                com.cedarsoftware.io.Primitives.class   // the utility class itself
        };

        // Verify true cases
        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Verify false cases
        for (Class<?> c : nonNativeTypes) {
            assertFalse("Did NOT expect native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
