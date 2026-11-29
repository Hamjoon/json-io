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
        // Types that are defined as native JSON types in Primitives
        Class<?>[] nativeTypes = {
                int.class, Integer.class,
                long.class, Long.class,
                double.class, Double.class,
                float.class, Float.class,
                short.class, Short.class,
                byte.class, Byte.class,
                boolean.class, Boolean.class,
                char.class, Character.class,
                String.class,
                BigInteger.class,
                BigDecimal.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Types that are NOT native JSON types
        Class<?>[] nonNativeTypes = {
                Object.class,
                Date.class,
                List.class,
                Void.class,
                Void.TYPE
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
