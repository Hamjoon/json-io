package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#isLogicalPrimitive(Class)}.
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
                java.util.Date.class,
                LocalDate.class,
                LocalDateTime.class,
                Instant.class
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
                Void.class
        };

        for (Class<?> c : nonLogical) {
            assertFalse("Expected non‑logical primitive: " + c.getName(),
                    MetaUtils.isLogicalPrimitive(c));
        }
    }
}
