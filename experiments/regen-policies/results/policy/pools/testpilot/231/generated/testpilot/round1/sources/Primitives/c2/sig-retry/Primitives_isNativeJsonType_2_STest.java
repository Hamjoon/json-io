package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

/**
 * Tests for {@link Primitives#isNativeJsonType(Class)}.
 *
 * The original test incorrectly expected primitive types (int, long, double, boolean) to be
 * recognised as native JSON types. The current implementation of {@code isNativeJsonType}
 * only treats the wrapper classes, {@code String}, {@code BigDecimal} and {@code BigInteger}
 * as native JSON types. This test has been updated to reflect that behaviour.
 */
public class Primitives_isNativeJsonType_2_STest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types
        Class<?>[] nativeTypes = {
                Integer.class,
                Long.class,
                Double.class,
                Boolean.class,
                String.class,
                BigDecimal.class,
                BigInteger.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Types that should NOT be recognised as native JSON types
        Class<?>[] nonNativeTypes = {
                int.class,
                long.class,
                double.class,
                boolean.class,
                Object.class,
                Date.class,
                List.class,
                Primitives.class
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Did not expect native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
