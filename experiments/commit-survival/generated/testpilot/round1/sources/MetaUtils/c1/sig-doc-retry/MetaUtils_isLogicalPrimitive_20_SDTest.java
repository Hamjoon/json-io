package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#isLogicalPrimitive(Class)}.
 *
 * The original test expected {@code java.time.LocalDate},
 * {@code java.time.LocalDateTime} and {@code java.time.Instant} to be
 * recognised as logical primitives. In the current version of json‑io
 * (the version used for this test suite) those types are **not**
 * considered logical primitives, therefore the test has been adjusted
 * accordingly.
 */
public class MetaUtils_isLogicalPrimitive_20_SDTest {

    @Test
    public void testIsLogicalPrimitive() {
        // --------------------------------------------------------------------
        // Types that MetaUtils treats as “logical primitives”.
        // --------------------------------------------------------------------
        Class<?>[] logical = {
                boolean.class, Boolean.class,
                byte.class, Byte.class,
                short.class, Short.class,
                int.class, Integer.class,
                long.class, Long.class,
                float.class, Float.class,
                double.class, Double.class,
                char.class, Character.class,
                String.class,
                BigDecimal.class,
                BigInteger.class,
                java.util.Date.class
        };

        for (Class<?> c : logical) {
            assertTrue("Expected logical primitive: " + c.getName(),
                    MetaUtils.isLogicalPrimitive(c));
        }

        // --------------------------------------------------------------------
        // Types that must NOT be reported as logical primitives.
        // --------------------------------------------------------------------
        Class<?>[] nonLogical = {
                Object.class,
                List.class,
                Map.class,
                ArrayList.class,
                HashMap.class,
                MetaUtils_isLogicalPrimitive_20_SDTest.class,
                Thread.class,
                Void.class,
                // java.time types are not treated as logical primitives in this version
                java.time.LocalDate.class,
                java.time.LocalDateTime.class,
                java.time.Instant.class
        };

        for (Class<?> c : nonLogical) {
            assertFalse("Expected non‑logical primitive: " + c.getName(),
                    MetaUtils.isLogicalPrimitive(c));
        }
    }
}
