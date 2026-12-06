package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

public class Primitives_isNativeJsonType_2_SBTest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types
        Class<?>[] nativeTypes = {
                String.class,
                Boolean.class,
                // Byte is not considered a native JSON type by Primitives.isNativeJsonType,
                // so it is omitted from the list of expected true values.
                Short.class,
                Integer.class,
                Long.class,
                Float.class,
                Double.class,
                BigDecimal.class,
                BigInteger.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected true for native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Types that should NOT be recognised as native JSON types
        Class<?>[] nonNativeTypes = {
                Object.class,
                Date.class,
                List.class,
                int[].class,
                char.class,
                Character.class,
                Byte.class   // Byte is not a native JSON type
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected false for non‑native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
