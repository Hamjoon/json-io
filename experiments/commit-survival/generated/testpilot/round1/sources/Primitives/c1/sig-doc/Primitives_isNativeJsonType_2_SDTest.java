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
 */
public class Primitives_isNativeJsonType_2_SDTest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types
        Class<?>[] nativeTypes = {
                int.class, long.class, boolean.class, double.class, char.class,
                byte.class, short.class, float.class,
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
                Object.class, Void.class, Primitives.class,
                Date.class, LocalDate.class
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected false for non‑native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
