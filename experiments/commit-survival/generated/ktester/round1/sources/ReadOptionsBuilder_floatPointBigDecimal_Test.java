package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_floatPointBigDecimal_Test {

    @Test
    void floatPointBigDecimal_setsDecimalTypeToBigDecimal() {
        // GIVEN: a fresh ReadOptionsBuilder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN: the floatPointBigDecimal option is applied
        builder.floatPointBigDecimal();
        // AND: the options are built
        ReadOptions readOptions = builder.build();
        // THEN: the resulting ReadOptions reports BIG_DECIMAL as the decimal handling strategy
        assertTrue(readOptions.isFloatingPointBigDecimal(), "Expected decimal handling to be BIG_DECIMAL after invoking floatPointBigDecimal()");
        // Also verify that the other decimal strategies are not selected
        assertFalse(readOptions.isFloatingPointDouble(), "Decimal handling should not be DOUBLE when BIG_DECIMAL is selected");
        assertFalse(readOptions.isFloatingPointBoth(), "Decimal handling should not be BOTH when BIG_DECIMAL is selected");
    }

    /**
     * A newly created builder should default to DOUBLE handling for floating‑point values.
     */
    @Test
    void defaultDecimalType_isDouble() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isFloatingPointDouble(), "Default decimal handling should be DOUBLE");
        assertFalse(options.isFloatingPointBigDecimal(), "Default decimal handling should not be BIG_DECIMAL");
        assertFalse(options.isFloatingPointBoth(), "Default decimal handling should not be BOTH");
    }

    /**
     * The method must return the same builder instance to allow fluent chaining.
     */
    @Test
    void floatPointBigDecimalReturnsBuilderForChaining() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        ReadOptionsBuilder returned = builder.floatPointBigDecimal();
        // THEN
        assertSame(builder, returned, "floatPointBigDecimal() should return the original builder for chaining");
    }

    /**
     * Calling {@code floatPointBigDecimal()} multiple times must leave the builder in the same state
     * (idempotent behavior).
     */
    @Test
    void floatPointBigDecimalIdempotent() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.floatPointBigDecimal().// second call should have no adverse effect
        floatPointBigDecimal();
        ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isFloatingPointBigDecimal(), "Decimal handling should remain BIG_DECIMAL after repeated calls");
        assertFalse(options.isFloatingPointDouble(), "Decimal handling should not revert to DOUBLE after repeated calls");
        assertFalse(options.isFloatingPointBoth(), "Decimal handling should not become BOTH after repeated calls");
    }

    /**
     * The last floating‑point configuration call wins.  Setting DOUBLE first and then BIG_DECIMAL
     * must result in BIG_DECIMAL.
     */
    @Test
    void floatPointBigDecimalOverridesPreviousSetting() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        // set to DOUBLE (default, but explicit)
        builder.floatPointDouble().// override with BIG_DECIMAL
        floatPointBigDecimal();
        ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isFloatingPointBigDecimal(), "BIG_DECIMAL should override the previous DOUBLE setting");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE should be cleared after BIG_DECIMAL is set");
        assertFalse(options.isFloatingPointBoth(), "BOTH should be cleared after BIG_DECIMAL is set");
    }

    /**
     * After configuring the builder with {@code floatPointBigDecimal()}, the built {@link ReadOptions}
     * must reflect that configuration.
     */
    @Test
    void floatPointBigDecimalBuildReflectsSetting() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.floatPointBigDecimal();
        ReadOptions builtOptions = builder.build();
        // THEN
        assertTrue(builtOptions.isFloatingPointBigDecimal(), "Built ReadOptions should report BIG_DECIMAL");
        assertFalse(builtOptions.isFloatingPointDouble(), "Built ReadOptions should not report DOUBLE");
        assertFalse(builtOptions.isFloatingPointBoth(), "Built ReadOptions should not report BOTH");
    }

    /**
     * If {@code floatPointBoth()} is called after {@code floatPointBigDecimal()}, the final state must be BOTH.
     */
    @Test
    void floatPointBigDecimalAfterBothResetsToBoth() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.floatPointBigDecimal().// later call should overwrite earlier setting
        floatPointBoth();
        ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isFloatingPointBoth(), "Calling floatPointBoth() after floatPointBigDecimal() should set BOTH");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE should be cleared when BOTH is set");
        assertFalse(options.isFloatingPointBigDecimal(), "BIG_DECIMAL should be cleared when BOTH is set");
    }
}