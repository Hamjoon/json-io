package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SDTest {

    @Test
    public void testIntegerTypeBoth() {
        // Build a ReadOptions instance with integerTypeBoth()
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBoth()
                .build();

        // Verify that the integer type handling is set to BOTH
        assertEquals("Integer type should be BOTH",
                ReadOptions.IntegerType.BOTH,
                options.getIntegerType());

        // Additional sanity checks: when BOTH is selected, the library should
        // return a Long for values that fit in a Long and a BigInteger for larger values.
        // We simulate this by using the internal helper that decides the concrete type.
        // The helper method is package‑private, so we access it via reflection.

        try {
            java.lang.reflect.Method decideMethod = ReadOptions.class
                    .getDeclaredMethod("decideIntegerType", java.math.BigDecimal.class);
            decideMethod.setAccessible(true);

            // Value that fits in a Long
            java.math.BigDecimal small = new java.math.BigDecimal(Long.MAX_VALUE);
            Object smallResult = decideMethod.invoke(options, small);
            assertTrue("Small number should be returned as Long", smallResult instanceof Long);

            // Value that exceeds Long.MAX_VALUE
            java.math.BigDecimal large = new java.math.BigDecimal("9223372036854775808"); // Long.MAX_VALUE + 1
            Object largeResult = decideMethod.invoke(options, large);
            assertTrue("Large number should be returned as BigInteger", largeResult instanceof java.math.BigInteger);
        } catch (Exception e) {
            fail("Reflection on decideIntegerType failed: " + e);
        }
    }
}
