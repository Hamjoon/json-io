package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SDTest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types
        Class<?>[] nativeTypes = new Class<?>[]{
                // primitives (byte is deliberately omitted because it is not treated as a native JSON type)
                boolean.class, short.class, int.class, long.class,
                float.class, double.class, char.class,

                // wrapper classes
                Boolean.class, Byte.class, Short.class, Integer.class, Long.class,
                Float.class, Double.class, Character.class,

                // common JSON‑compatible types
                String.class, BigInteger.class, BigDecimal.class, Date.class
        };

        // Types that should NOT be recognised as native JSON types
        Class<?>[] nonNativeTypes = new Class<?>[]{
                Object.class,
                List.class,
                Map.class,
                Primitives_isNativeJsonType_2_SDTest.class, // a custom class
                Void.class
        };

        // Verify true cases
        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Verify false cases
        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
