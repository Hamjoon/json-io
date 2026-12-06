package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_integerTypeBigInteger_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    private static Stream<Arguments> integerTypeScenarios() {
        return Stream.of(// Default state (no configuration)
        Arguments.of(new ReadOptionsBuilder(), // no method to invoke before build
        null, // isIntegerTypeLong
        true, // isIntegerTypeBoth
        false, // isIntegerTypeBigInteger
        false), // integerTypeBigInteger() on a fresh builder
        Arguments.of(new ReadOptionsBuilder(), // placeholder – we will invoke in test
        (Runnable) () -> {
        }, false, true, false), // integerTypeLong() then integerTypeBigInteger()
        Arguments.of(new ReadOptionsBuilder(), // placeholder – handled in test
        (Runnable) () -> {
        }, false, true, false), // integerTypeBoth() then integerTypeBigInteger()
        Arguments.of(new ReadOptionsBuilder(), // placeholder – handled in test
        (Runnable) () -> {
        }, false, true, false), // integerTypeBigInteger() then integerTypeLong()
        Arguments.of(new ReadOptionsBuilder(), // placeholder – handled in test
        (Runnable) () -> {
        }, true, false, false));
    }

    @Test
    void integerTypeBigInteger_setsBothIntegerMode() {
        // given – a fresh ReadOptionsBuilder (already created in @BeforeEach)
        // when – the integerTypeBigInteger method is invoked
        builder.integerTypeBigInteger();
        ReadOptions readOptions = builder.build();
        // then – the resulting ReadOptions should be configured for BOTH integer handling
        assertTrue(readOptions.isIntegerTypeBoth(), "integerTypeBigInteger() should configure integer handling to BOTH");
        // and – the other integer mode flags should be false
        assertFalse(readOptions.isIntegerTypeLong(), "Long integer mode should not be active after integerTypeBigInteger()");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "BigInteger integer mode should not be active after integerTypeBigInteger()");
    }

    @Test
    void defaultIntegerHandling_isLong() {
        // given – a fresh builder (created in @BeforeEach)
        // when – we build the options without any integer‑type configuration
        ReadOptions readOptions = builder.build();
        // then – the default is LONG and the other flags are false
        assertTrue(readOptions.isIntegerTypeLong(), "Default integer handling should be LONG");
        assertFalse(readOptions.isIntegerTypeBoth(), "Default integer handling should not be BOTH");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "Default integer handling should not be BIG_INTEGER");
    }

    @Test
    void integerTypeBigInteger_returnsSameBuilder_andSetsBoth() {
        // when – invoke the method
        ReadOptionsBuilder returned = builder.integerTypeBigInteger();
        // then – the builder itself is returned (method chaining)
        assertSame(builder, returned, "integerTypeBigInteger() must return the same builder instance");
        // and – the built options report BOTH = true, LONG = false, BIG_INTEGER = false
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeBoth(), "integerTypeBigInteger() should configure integer handling to BOTH");
        assertFalse(readOptions.isIntegerTypeLong(), "Long integer mode should be disabled after integerTypeBigInteger()");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "BigInteger integer mode should be disabled after integerTypeBigInteger()");
    }

    @Test
    void integerTypeBigInteger_idempotentWhenCalledMultipleTimes() {
        // when – call the method twice
        ReadOptionsBuilder first = builder.integerTypeBigInteger();
        ReadOptionsBuilder second = builder.integerTypeBigInteger();
        // then – both calls return the same instance
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
        // and – the predicates remain unchanged (BOTH true, others false)
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeBoth(), "BOTH should stay true after repeated calls");
        assertFalse(readOptions.isIntegerTypeLong(), "Long should stay false after repeated calls");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "BigInteger should stay false after repeated calls");
    }

    @Test
    void integerTypeLong_then_integerTypeBigInteger_overwritesPreviousSetting() {
        // given – set to LONG first
        builder.integerTypeLong();
        // when – switch to BOTH via integerTypeBigInteger()
        builder.integerTypeBigInteger();
        // then – BOTH is true, LONG is false
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeBoth(), "Calling integerTypeBigInteger() should overwrite LONG and set BOTH");
        assertFalse(readOptions.isIntegerTypeLong(), "Long mode should be cleared after integerTypeBigInteger()");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "BigInteger mode should remain false (BOTH is the active mode)");
    }

    @Test
    void integerTypeBoth_then_integerTypeBigInteger_isIdempotent() {
        // given – set to BOTH explicitly
        builder.integerTypeBoth();
        // when – call integerTypeBigInteger() again
        builder.integerTypeBigInteger();
        // then – state stays BOTH
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeBoth(), "Both should remain true when integerTypeBigInteger() is called on an already BOTH configuration");
        assertFalse(readOptions.isIntegerTypeLong(), "Long should remain false");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "BigInteger should remain false");
    }

    @Test
    void integerTypeBigInteger_then_integerTypeLong_revertsToLong() {
        // given – set to BOTH first
        builder.integerTypeBigInteger();
        // when – change to LONG
        builder.integerTypeLong();
        // then – LONG is true, BOTH is false
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isIntegerTypeLong(), "Calling integerTypeLong() after integerTypeBigInteger() should revert to LONG");
        assertFalse(readOptions.isIntegerTypeBoth(), "Both should be cleared after switching back to LONG");
        assertFalse(readOptions.isIntegerTypeBigInteger(), "BigInteger should stay false");
    }
}