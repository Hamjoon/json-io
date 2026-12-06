package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

/**
 * Tests for {@link MetaUtils#isLogicalPrimitive(Class)}.
 */
public class MetaUtils_isLogicalPrimitive_20_STest {

    @Test
    public void testIsLogicalPrimitive() {
        // Types that should be considered logical primitives
        Class<?>[] logicalPrimitives = new Class<?>[]{
                boolean.class, Boolean.class,
                byte.class, Byte.class,
                short.class, Short.class,
                int.class, Integer.class,
                long.class, Long.class,
                float.class, Float.class,
                double.class, Double.class,
                char.class, Character.class,
                String.class,
                // CharSequence is NOT treated as a logical primitive by MetaUtils, so it is omitted here
                BigDecimal.class,
                BigInteger.class,
                Date.class,
                Enum.class // any enum type is a logical primitive; we test with a concrete enum below
        };

        // Verify true for each logical primitive type
        for (Class<?> c : logicalPrimitives) {
            // Special handling for Enum.class – we need a concrete enum class
            if (c == Enum.class) {
                assertTrue("Enum type should be logical primitive", MetaUtils.isLogicalPrimitive(TestEnum.class));
            } else {
                assertTrue("Class " + c.getName() + " should be logical primitive", MetaUtils.isLogicalPrimitive(c));
            }
        }

        // Types that should NOT be considered logical primitives
        Class<?>[] nonLogicalPrimitives = new Class<?>[]{
                Object.class,
                List.class,
                int[].class,
                Void.class,
                CharSequence.class, // now correctly expected to be non‑logical primitive
                MetaUtils_isLogicalPrimitive_20_STest.class // a random user class
        };

        // Verify false for each non‑logical primitive type
        for (Class<?> c : nonLogicalPrimitives) {
            assertFalse("Class " + c.getName() + " should NOT be logical primitive", MetaUtils.isLogicalPrimitive(c));
        }
    }

    // Simple enum used for the Enum test case
    private enum TestEnum {
        ONE, TWO
    }
}
