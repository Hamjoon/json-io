package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Primitives#isNativeJsonType(Class)}.
 */
public class Primitives_isNativeJsonType_2_SDTest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types
        Class<?>[] nativeTypes = {
                int.class, long.class, double.class, boolean.class, char.class,
                Integer.class, Long.class, Double.class, Boolean.class, Character.class,
                String.class, BigDecimal.class, BigInteger.class
        };

        // Types that should NOT be recognised as native JSON types
        Class<?>[] nonNativeTypes = {
                Object.class,
                List.class,
                Map.class,
                ArrayList.class,
                HashMap.class,
                Date.class,
                Void.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
