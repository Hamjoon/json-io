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
 */
public class Primitives_isNativeJsonType_2_STest {

    @Test
    public void testIsNativeJsonType() {
        // Types that json‑io treats as native JSON values (no type metadata required)
        Class<?>[] nativeTypes = {
                int.class, Integer.class,
                long.class, Long.class,
                short.class, Short.class,
                byte.class, Byte.class,
                double.class, Double.class,
                float.class, Float.class,
                boolean.class, Boolean.class,
                char.class, Character.class,
                String.class,
                BigDecimal.class,
                BigInteger.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type for " + c.getName(), Primitives.isNativeJsonType(c));
        }

        // Types that are NOT considered native JSON values
        Class<?>[] nonNativeTypes = {
                Object.class,
                List.class,
                Map.class,
                java.util.Date.class,
                Primitives_isNativeJsonType_2_STest.class   // a custom class
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type for " + c.getName(), Primitives.isNativeJsonType(c));
        }
    }
}
