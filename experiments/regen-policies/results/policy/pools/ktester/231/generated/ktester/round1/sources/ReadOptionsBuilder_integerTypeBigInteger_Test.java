package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_integerTypeBigInteger_Test {

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideBasicScenarios() {
        // Scenario 1: fresh builder
        ReadOptionsBuilder fresh = new ReadOptionsBuilder().integerTypeBigInteger();
        // Scenario 2: chaining after setting LONG
        ReadOptionsBuilder chaining = new ReadOptionsBuilder().integerTypeLong().integerTypeBigInteger();
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("Calling integerTypeBigInteger() on a fresh builder", fresh), org.junit.jupiter.params.provider.Arguments.of("Method chaining: integerTypeLong() then integerTypeBigInteger()", chaining));
    }

    @Test
    void integerTypeBigInteger_setsIntegerTypeBoth() {
        // Build options using the method under test
        ReadOptions options = new ReadOptionsBuilder().integerTypeBigInteger().build();
        // The builder method sets the integer type to BOTH (as per implementation)
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBigInteger() should configure integer type to BOTH");
        assertFalse(options.isIntegerTypeLong(), "integer type should not be LONG after integerTypeBigInteger()");
        assertFalse(options.isIntegerTypeBigInteger(), "integer type should not be BIG_INTEGER after integerTypeBigInteger()");
    }

    /* -------------------------------------------------------------
     *  Idempotence – calling the method twice leaves state unchanged
     * ------------------------------------------------------------- */
    @Test
    void integerTypeBigInteger_idempotent_whenCalledTwice() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().integerTypeBigInteger().// second call
        integerTypeBigInteger();
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeBoth(), "Second call to integerTypeBigInteger() must keep integer type BOTH");
        assertFalse(options.isIntegerTypeLong(), "Integer type should remain not LONG");
        assertFalse(options.isIntegerTypeBigInteger(), "Integer type should remain not BIG_INTEGER");
    }

    /* -------------------------------------------------------------
     *  Builder identity – method returns the same builder instance
     * ------------------------------------------------------------- */
    @Test
    void integerTypeBigInteger_returnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.integerTypeBigInteger();
        assertSame(builder, returned, "integerTypeBigInteger() must return the same builder instance for chaining");
        // also verify the integer type is set correctly
        assertTrue(returned.build().isIntegerTypeBoth(), "Returned builder must have integer type BOTH");
    }

    /* -------------------------------------------------------------
     *  Overriding after other integer‑type settings
     * ------------------------------------------------------------- */
    @Test
    void integerTypeBigInteger_overriddenBySubsequentIntegerTypeLong() {
        ReadOptions options = new ReadOptionsBuilder().// set to LONG
        integerTypeLong().// change to BOTH
        integerTypeBigInteger().// override back to LONG
        integerTypeLong().build();
        assertTrue(options.isIntegerTypeLong(), "Last call to integerTypeLong() should result in LONG mode");
        assertFalse(options.isIntegerTypeBoth(), "LONG mode must not report BOTH");
        assertFalse(options.isIntegerTypeBigInteger(), "LONG mode must not report BIG_INTEGER");
    }

    /* -------------------------------------------------------------
     *  No side‑effects on other options
     * ------------------------------------------------------------- */
    @Test
    void integerTypeBigInteger_doesNotAffectOtherOptions() {
        // Configure a variety of unrelated options
        ReadOptionsBuilder builder = new ReadOptionsBuilder().maxDepth(2000).lruSize(5000).allowNanAndInfinity(true).// sets decimal handling to BIG_DECIMAL
        floatPointBigDecimal();
        // Apply the integer type change
        builder.integerTypeBigInteger();
        ReadOptions options = builder.build();
        // Verify integer handling
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBigInteger() must set integer handling to BOTH");
        // Verify that unrelated options retain the values we set earlier
        assertEquals(2000, options.getMaxDepth(), "maxDepth should remain the value set before integerTypeBigInteger()");
        assertEquals(5000, options.getLruSize(), "lruSize should remain the value set before integerTypeBigInteger()");
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity should remain true after integerTypeBigInteger()");
        assertTrue(options.isFloatingPointBigDecimal(), "Decimal handling should stay BIG_DECIMAL after integerTypeBigInteger()");
    }

    /* -------------------------------------------------------------
     *  Calling integerTypeBoth() before integerTypeBigInteger()
     * ------------------------------------------------------------- */
    @Test
    void integerTypeBigInteger_keepsModeWhenAlreadyBoth() {
        ReadOptions options = new ReadOptionsBuilder().// already BOTH
        integerTypeBoth().// should keep BOTH
        integerTypeBigInteger().build();
        assertTrue(options.isIntegerTypeBoth(), "Integer type should remain BOTH when integerTypeBigInteger() is called after integerTypeBoth()");
        assertFalse(options.isIntegerTypeLong(), "Integer type should not be LONG");
        assertFalse(options.isIntegerTypeBigInteger(), "Integer type should not be BIG_INTEGER");
    }

    /* -------------------------------------------------------------
     *  Parameterized test covering the two basic scenarios described
     *  in the first JSON group (fresh builder and method‑chaining case)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideBasicScenarios")
    void integerTypeBigInteger_basicScenarios(String description, ReadOptionsBuilder builder) {
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeBoth(), description + " – isIntegerTypeBoth should be true");
        assertFalse(options.isIntegerTypeLong(), description + " – isIntegerTypeLong should be false");
        assertFalse(options.isIntegerTypeBigInteger(), description + " – isIntegerTypeBigInteger should be false");
    }
}
