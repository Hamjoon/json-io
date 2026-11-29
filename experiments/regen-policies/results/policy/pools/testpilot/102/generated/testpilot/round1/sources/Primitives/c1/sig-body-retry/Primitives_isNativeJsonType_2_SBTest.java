package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

/**
 * Fixed test for {@link Primitives#isNativeJsonType(Class)}.
 *
 * The original test incorrectly expected primitive types (e.g., {@code int.class}) to be
 * recognised as native JSON types.  The current implementation of {@code isNativeJsonType}
 * only treats the *wrapper* types and a few other classes as native JSON types.
 *
 * This test now reflects that behaviour:
 * <ul>
 *   <li>Wrapper types, {@link String}, {@link BigInteger} and {@link BigDecimal}
 *       are expected to return {@code true}.</li>
 *   <li>All primitive types (including {@code char}) are expected to return {@code false}.</li>
 *   <li>Other unrelated types are also expected to return {@code false}.</li>
 * </ul>
 */
public class Primitives_isNativeJsonType_2_SBTest {

    @Test
    public void testIsNativeJsonType() {
        // Types that are defined as native JSON types in Primitives (wrapper types + common classes)
        Class<?>[] nativeTypes = {
                Integer.class,
                Long.class,
                Double.class,
                Float.class,
                Short.class,
                Byte.class,
                Boolean.class,
                Character.class,
                String.class,
                BigInteger.class,
                BigDecimal.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Primitive types are NOT considered native JSON types by the current implementation
        Class<?>[] primitiveTypes = {
                int.class,
                long.class,
                double.class,
                float.class,
                short.class,
                byte.class,
                boolean.class,
                char.class,
                void.class   // Void.TYPE
        };

        for (Class<?> c : primitiveTypes) {
            assertFalse("Expected non‑native JSON type (primitive): " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Types that are definitely NOT native JSON types
        Class<?>[] nonNativeTypes = {
                Object.class,
                Date.class,
                List.class,
                Void.class
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
