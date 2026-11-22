package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_floatPointDouble_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release reference – helps GC and makes test intent explicit
        builder = null;
    }

    @Test
    void floatPointDoubleShouldSetDecimalTypeToDoubleAndReturnBuilder() {
        // GIVEN – a fresh ReadOptionsBuilder (already prepared in @BeforeEach)
        // WHEN – the method under test is invoked
        ReadOptionsBuilder returnedBuilder = builder.floatPointDouble();
        ReadOptions readOptions = builder.build();
        // THEN – the builder returns itself (fluent API)
        assertSame(builder, returnedBuilder, "floatPointDouble should return the same builder instance");
        // AND – the resulting ReadOptions reports the decimal type as DOUBLE
        assertTrue(readOptions.isFloatingPointDouble(), "ReadOptions should report floating point values as DOUBLE after calling floatPointDouble()");
        // The other decimal type flags must be false
        assertFalse(readOptions.isFloatingPointBigDecimal(), "ReadOptions should not report BIG_DECIMAL after calling floatPointDouble()");
        assertFalse(readOptions.isFloatingPointBoth(), "ReadOptions should not report BOTH after calling floatPointDouble()");
    }

    /**
     * Verify that a previous call to {@code floatPointBigDecimal()} is overridden by {@code floatPointDouble()}.
     */
    @Test
    void floatPointDoubleOverridesPreviousBigDecimalSetting() {
        // GIVEN – set a different decimal mode first
        builder.floatPointBigDecimal();
        // WHEN – call the method under test
        ReadOptionsBuilder returnedBuilder = builder.floatPointDouble();
        ReadOptions readOptions = builder.build();
        // THEN – builder should still be the same instance
        assertSame(builder, returnedBuilder, "floatPointDouble should return the same builder instance even after prior configuration");
        // AND – the final decimal type must be DOUBLE
        assertTrue(readOptions.isFloatingPointDouble(), "After calling floatPointDouble(), decimal type must be DOUBLE even if BIG_DECIMAL was set before");
        assertFalse(readOptions.isFloatingPointBigDecimal(), "BigDecimal flag must be false after overriding with floatPointDouble()");
        assertFalse(readOptions.isFloatingPointBoth(), "Both flag must be false after overriding with floatPointDouble()");
    }

    /**
     * Verify that a previous call to {@code floatPointBoth()} is overridden by {@code floatPointDouble()}.
     */
    @Test
    void floatPointDoubleOverridesPreviousBothSetting() {
        // GIVEN – set the "both" mode first
        builder.floatPointBoth();
        // WHEN – invoke the method under test
        ReadOptionsBuilder returnedBuilder = builder.floatPointDouble();
        ReadOptions readOptions = builder.build();
        // THEN – fluent API contract
        assertSame(builder, returnedBuilder, "floatPointDouble should return the same builder instance even after prior configuration");
        // AND – ensure the decimal mode is now DOUBLE
        assertTrue(readOptions.isFloatingPointDouble(), "After calling floatPointDouble(), decimal type must be DOUBLE even if BOTH was set before");
        assertFalse(readOptions.isFloatingPointBigDecimal(), "BigDecimal flag must be false after overriding with floatPointDouble()");
        assertFalse(readOptions.isFloatingPointBoth(), "Both flag must be false after overriding with floatPointDouble()");
    }
}
