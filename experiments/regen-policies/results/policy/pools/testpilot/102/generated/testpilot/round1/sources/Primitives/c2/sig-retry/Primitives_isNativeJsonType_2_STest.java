package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Primitives#isNativeJsonType(Class)}.
 *
 * The json‑io library treats only certain *object* types as native JSON values.
 * Primitive types (int, long, …) are not considered native because they are not
 * objects and therefore never appear as a class token in the serialized stream.
 * This test reflects that behaviour by asserting {@code true} only for the
 * wrapper and other object types that json‑io recognises as native JSON types.
 */
public class Primitives_isNativeJsonType_2_STest {

    @Test
    public void testIsNativeJsonType() {
        // Types that json‑io treats as native JSON values (no type metadata required)
        Class<?>[] nativeTypes = {
                Integer.class,
                Long.class,
                Short.class,
                Byte.class,
                Double.class,
                Float.class,
                Boolean.class,
                Character.class,
                String.class,
                BigDecimal.class,
                BigInteger.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type for " + c.getName(),
                       Primitives.isNativeJsonType(c));
        }

        // Types that are NOT considered native JSON values
        Class<?>[] nonNativeTypes = {
                int.class, long.class, short.class, byte.class,
                double.class, float.class, boolean.class, char.class,
                Object.class,
                List.class,
                Map.class,
                java.util.Date.class,
                Primitives_isNativeJsonType_2_STest.class   // a custom class
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type for " + c.getName(),
                        Primitives.isNativeJsonType(c));
        }
    }
}
