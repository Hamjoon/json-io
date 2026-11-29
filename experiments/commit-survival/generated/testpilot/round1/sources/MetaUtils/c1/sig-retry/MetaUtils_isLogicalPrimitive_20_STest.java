package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_isLogicalPrimitive_20_STest {

    @Test
    public void testIsLogicalPrimitive() {
        // Classes that should be recognised as logical primitives
        Class<?>[] logicalPrimitives = new Class<?>[]{
                // primitive types
                boolean.class, byte.class, short.class, int.class,
                long.class, float.class, double.class, char.class,
                // wrapper types
                Boolean.class, Byte.class, Short.class, Integer.class,
                Long.class, Float.class, Double.class, Character.class,
                // common logical primitive types
                String.class, java.math.BigDecimal.class, java.math.BigInteger.class,
                // java.util.Date is treated as a logical primitive by MetaUtils
                java.util.Date.class
        };

        // Classes that should NOT be recognised as logical primitives
        Class<?>[] nonLogicalPrimitives = new Class<?>[]{
                Object.class,
                java.util.List.class,
                java.util.Map.class,
                java.time.LocalDate.class,
                java.time.Instant.class,
                java.io.File.class,
                MetaUtils_isLogicalPrimitive_20_STest.class // an arbitrary user class
        };

        // Verify true cases
        for (Class<?> c : logicalPrimitives) {
            assertTrue("Expected logical primitive for: " + c.getName(),
                    MetaUtils.isLogicalPrimitive(c));
        }

        // Verify false cases
        for (Class<?> c : nonLogicalPrimitives) {
            assertFalse("Did NOT expect logical primitive for: " + c.getName(),
                    MetaUtils.isLogicalPrimitive(c));
        }
    }
}
