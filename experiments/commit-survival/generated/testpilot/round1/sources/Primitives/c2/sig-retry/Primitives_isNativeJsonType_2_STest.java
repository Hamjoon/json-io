package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class Primitives_isNativeJsonType_2_STest {

    @Test
    public void testIsNativeJsonType() {
        // Types that the library treats as native JSON types (wrapper classes and other supported types)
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
                BigDecimal.class,
                BigInteger.class,
                Date.class,
                Calendar.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type for " + c.getName(),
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
                char.class
        };

        for (Class<?> c : primitiveTypes) {
            assertFalse("Expected non‑native JSON type for primitive " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Types that should NOT be considered native JSON types
        Class<?>[] nonNativeTypes = {
                Object.class,
                List.class,
                Map.class,
                Primitives.class,
                Thread.class
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type for " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
