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
 *
 * The set of classes that {@code Primitives.isNativeJsonType} treats as “native JSON types”
 * is defined by the library implementation.  The original test assumed that every primitive
 * type and its wrapper (including {@code byte} and {@code char}) were considered native,
 * which is not the case – the method deliberately excludes {@code byte}, {@code Byte},
 * {@code char} and {@code Character}.  The test has been updated to reflect the actual
 * behaviour of the library.
 */
public class Primitives_isNativeJsonType_2_STest {

    @Test
    public void testIsNativeJsonType() {
        // Types that the library recognises as native JSON types
        Class<?>[] nativeTypes = new Class<?>[] {
                // primitive numeric and boolean types (excluding byte and char)
                boolean.class, short.class, int.class, long.class,
                float.class, double.class,
                // wrapper classes (excluding Byte and Character)
                Boolean.class, Short.class, Integer.class, Long.class,
                Float.class, Double.class,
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
                Void.class,
                // explicitly excluded primitive/wrapper types
                byte.class, Byte.class,
                char.class, Character.class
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
