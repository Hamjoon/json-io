package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_isLogicalPrimitive_20_SDTest {

    private enum TestEnum { A, B }

    @Test
    public void testIsLogicalPrimitive() {
        // Types that should be recognised as logical primitives
        Class<?>[] logical = {
                int.class, Integer.class,
                long.class, Long.class,
                double.class, Double.class,
                boolean.class, Boolean.class,
                char.class, Character.class,
                String.class,
                java.math.BigDecimal.class,
                java.math.BigInteger.class,
                TestEnum.class
        };

        for (Class<?> c : logical) {
            assertTrue("Expected logical primitive for " + c.getName(),
                    MetaUtils.isLogicalPrimitive(c));
        }

        // Types that should NOT be recognised as logical primitives
        Class<?>[] nonLogical = {
                Object.class,
                java.util.ArrayList.class,
                java.util.HashMap.class,
                java.time.LocalDate.class,
                MetaUtils_isLogicalPrimitive_20_SDTest.class
        };

        for (Class<?> c : nonLogical) {
            assertFalse("Expected non‑logical primitive for " + c.getName(),
                    MetaUtils.isLogicalPrimitive(c));
        }
    }
}
