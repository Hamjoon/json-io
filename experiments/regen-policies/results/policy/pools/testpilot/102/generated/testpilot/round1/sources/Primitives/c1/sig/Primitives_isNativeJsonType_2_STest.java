package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Tests for {@link Primitives#isNativeJsonType(Class)}.
 */
public class Primitives_isNativeJsonType_2_STest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types
        Class<?>[] nativeTypes = new Class<?>[] {
                // primitives
                boolean.class, byte.class, short.class, int.class, long.class,
                float.class, double.class, char.class,
                // wrapper classes
                Boolean.class, Byte.class, Short.class, Integer.class, Long.class,
                Float.class, Double.class, Character.class,
                // other common JSON‑compatible types
                String.class, BigInteger.class, BigDecimal.class,
                Date.class, Timestamp.class
        };

        // Types that should NOT be recognised as native JSON types
        Class<?>[] nonNativeTypes = new Class<?>[] {
                Object.class,
                ArrayList.class,
                HashMap.class,
                Primitives_isNativeJsonType_2_STest.class, // a custom class
                int[].class,          // array type
                Void.class
        };

        // Verify all expected native types return true
        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Verify all expected non‑native types return false
        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Null should be treated as non‑native (method is expected to return false)
        assertFalse("Null class should not be considered native JSON type",
                Primitives.isNativeJsonType(null));
    }
}
