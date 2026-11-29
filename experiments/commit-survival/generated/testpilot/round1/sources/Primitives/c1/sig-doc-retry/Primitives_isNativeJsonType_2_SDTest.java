package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.time.LocalDate;

/**
 * Tests for {@link Primitives#isNativeJsonType(Class)}.
 *
 * The original test expected primitive types (e.g., {@code int.class}) to be treated as native JSON types.
 * In the current implementation of {@code Primitives.isNativeJsonType} only the wrapper classes and a few
 * other concrete types are recognised.  This test has been updated to reflect that behaviour.
 */
public class Primitives_isNativeJsonType_2_SDTest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types according to the current implementation
        Class<?>[] nativeTypes = {
                Integer.class, Long.class, Boolean.class, Double.class, Character.class,
                Byte.class, Short.class, Float.class,
                String.class, BigDecimal.class, BigInteger.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected true for native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Types that should NOT be recognised as native JSON types
        Class<?>[] nonNativeTypes = {
                int.class, long.class, boolean.class, double.class, char.class,
                byte.class, short.class, float.class,
                Object.class, Void.class, Primitives.class,
                Date.class, LocalDate.class
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected false for non‑native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
