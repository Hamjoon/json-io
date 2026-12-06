package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_floatPointBoth_Test {

    /**
     * Dummy class used for unknown type testing.
     */
    private static class SomeClass {
    }

    @Test
    void defaultFloatingPointIsDouble() {
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isFloatingPointDouble(), "Default should be double precision");
        assertFalse(options.isFloatingPointBigDecimal(), "Default should not be big‑decimal");
        assertFalse(options.isFloatingPointBoth(), "Default should not be both");
    }

    @Test
    void floatPointBothSetsBothAndOverridesPreviousSettings() {
        // arrange – start with a builder that explicitly sets another mode
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// set to DOUBLE first
        floatPointDouble().// then switch to BOTH
        floatPointBoth();
        // act
        ReadOptions options = builder.build();
        // assert – the BOTH mode wins, others are cleared
        assertTrue(options.isFloatingPointBoth(), "floatPointBoth() should enable BOTH mode");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE mode must be cleared when BOTH is selected");
        assertFalse(options.isFloatingPointBigDecimal(), "BIG_DECIMAL mode must be cleared when BOTH is selected");
    }

    @Test
    void floatPointBothWorksWhenCalledFirst() {
        ReadOptions options = new ReadOptionsBuilder().floatPointBoth().build();
        assertTrue(options.isFloatingPointBoth(), "Calling floatPointBoth() should enable BOTH mode");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE mode must be false when BOTH is selected");
        assertFalse(options.isFloatingPointBigDecimal(), "BIG_DECIMAL mode must be false when BOTH is selected");
    }

    @Test
    void chainingOtherOptionsDoesNotAffectFloatingPointBoth() {
        ReadOptions options = new ReadOptionsBuilder().floatPointBoth().maxDepth(// unrelated option
        123).setLocale(// another unrelated option
        java.util.Locale.US).build();
        assertTrue(options.isFloatingPointBoth(), "floatPointBoth() should remain true after chaining other options");
        assertThat(options.getMaxDepth()).isEqualTo(123);
        assertThat(options.getConverterOptions().getLocale()).isEqualTo(java.util.Locale.US);
    }

    @Test
    void builderStartsWithDoubleDecimalMode() {
        // Verify the builder's default before any method call
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointDouble(), "Initially the decimal type must be DOUBLE");
        assertFalse(options.isFloatingPointBigDecimal(), "Initially BIG_DECIMAL must be false");
        assertFalse(options.isFloatingPointBoth(), "Initially BOTH must be false");
    }

    @Test
    void floatPointBothReturnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder after = builder.floatPointBoth();
        assertSame(builder, after, "floatPointBoth() must return the same builder for fluent chaining");
    }

    @Test
    void floatPointBothIdempotent() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().floatPointBoth();
        ReadOptionsBuilder secondCall = builder.floatPointBoth();
        assertSame(builder, secondCall, "Repeated calls should return the same builder instance");
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBoth(), "Decimal mode should remain BOTH after repeated calls");
    }

    @Test
    void floatPointBothThenFloatPointDoubleRevertsToDouble() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().floatPointBoth().floatPointDouble();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointDouble(), "floatPointDouble() after BOTH should set mode to DOUBLE");
        assertFalse(options.isFloatingPointBoth(), "BOTH mode must be cleared after switching to DOUBLE");
        assertFalse(options.isFloatingPointBigDecimal(), "BIG_DECIMAL must remain false after switching to DOUBLE");
    }

    @Test
    void floatPointBothOverridesPreviousBigDecimalSetting() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// set BIG_DECIMAL first
        floatPointBigDecimal().// then override with BOTH
        floatPointBoth();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBoth(), "floatPointBoth() should override BIG_DECIMAL and enable BOTH");
        assertFalse(options.isFloatingPointBigDecimal(), "BIG_DECIMAL must be cleared after overriding with BOTH");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE must be false when BOTH is selected");
    }

    @Test
    void floatPointBothOverridesPreviousDoubleSetting() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// explicit DOUBLE
        floatPointDouble().// override with BOTH
        floatPointBoth();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBoth(), "floatPointBoth() should override DOUBLE and enable BOTH");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE must be cleared after overriding with BOTH");
        assertFalse(options.isFloatingPointBigDecimal(), "BIG_DECIMAL must be false when BOTH is selected");
    }

    @Test
    void floatPointBothDoesNotAffectAllowNanAndInfinityOrUnknownType() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().allowNanAndInfinity(true).unknownTypeClass(SomeClass.class).floatPointBoth();
        ReadOptions options = builder.build();
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity should remain true after floatPointBoth()");
        assertEquals(SomeClass.class, options.getUnknownTypeClass(), "unknownTypeClass should remain unchanged after floatPointBoth()");
        assertTrue(options.isFloatingPointBoth(), "Decimal mode must be BOTH");
    }

    @Test
    void floatPointBothPreservesIntegerHandling() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().integerTypeBigInteger().floatPointBoth();
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeBigInteger(), "Integer handling should stay BIG_INTEGER after changing decimal mode");
        assertTrue(options.isFloatingPointBoth(), "Decimal mode must be BOTH");
    }

    @Test
    void fluentChainMultipleDecimalSettings_LastOneWins() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().floatPointDouble().floatPointBigDecimal().floatPointBoth().// final call should set DOUBLE
        floatPointDouble();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointDouble(), "The last decimal‑setting call (floatPointDouble) should determine final state");
        assertFalse(options.isFloatingPointBoth(), "BOTH must be cleared after final DOUBLE call");
        assertFalse(options.isFloatingPointBigDecimal(), "BIG_DECIMAL must be cleared after final DOUBLE call");
    }

    @Test
    void fluentChainAlternatingBothAndBigDecimal_FinalBothWins() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().floatPointBoth().floatPointBigDecimal().// final call sets BOTH
        floatPointBoth();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBoth(), "Final call to floatPointBoth() should leave mode as BOTH");
        assertFalse(options.isFloatingPointBigDecimal(), "BIG_DECIMAL must be cleared after final BOTH call");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE must be false when BOTH is selected");
    }

    @Test
    void builderReferenceRemainsConstantAcrossAllCalls() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder after1 = builder.floatPointDouble();
        ReadOptionsBuilder after2 = after1.floatPointBigDecimal();
        ReadOptionsBuilder after3 = after2.floatPointBoth();
        ReadOptionsBuilder after4 = after3.maxDepth(10);
        assertAll(() -> assertSame(builder, after1, "floatPointDouble should return same instance"), () -> assertSame(builder, after2, "floatPointBigDecimal should return same instance"), () -> assertSame(builder, after3, "floatPointBoth should return same instance"), () -> assertSame(builder, after4, "maxDepth should return same instance"));
    }
}
