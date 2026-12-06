package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;

public class Primitives_isNativeJsonType_2_SBTest {

    @Test
    public void testIsNativeJsonType() {
        // Types that Primitives.isNativeJsonType should recognise as native JSON types
        Class<?>[] nativeTypes = {
                String.class,
                Boolean.class,
                // primitive numeric and character types are recognised as native JSON types
                byte.class,
                short.class,
                int.class,
                long.class,
                float.class,
                double.class,
                char.class,
                // big number types are also recognised
                BigDecimal.class,
                BigInteger.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Types that should NOT be considered native JSON types
        Class<?>[] nonNativeTypes = {
                Object.class,
                java.util.ArrayList.class,
                java.util.HashMap.class,
                Void.class,
                int[].class,
                java.time.LocalDate.class
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
