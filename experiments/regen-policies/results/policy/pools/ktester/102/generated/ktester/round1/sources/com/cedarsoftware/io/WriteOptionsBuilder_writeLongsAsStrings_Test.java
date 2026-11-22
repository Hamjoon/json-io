package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_writeLongsAsStrings_Test {

    /**
     * Instance under test – created fresh for each test case.
     */
    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // The builder has a no‑arg constructor that populates all default
        // settings, so we can safely create a new instance for every test.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        builder = null;
    }

    private static Stream<Boolean> booleanProvider() {
        return Stream.of(Boolean.TRUE, Boolean.FALSE);
    }

    @Test
    void writeLongsAsStrings_true_setsOption() {
        // given – a fresh builder (already created in @BeforeEach)
        // when – the method under test is invoked with true
        builder.writeLongsAsStrings(true);
        WriteOptions options = builder.build();
        // then – the resulting WriteOptions reports the flag as true
        assertTrue(options.isWriteLongsAsStrings(), "writeLongsAsStrings(true) should enable the option");
    }

    @Test
    void writeLongsAsStrings_false_setsOption() {
        // given – a fresh builder (already created in @BeforeEach)
        // when – the method under test is invoked with false
        builder.writeLongsAsStrings(false);
        WriteOptions options = builder.build();
        // then – the resulting WriteOptions reports the flag as false
        assertFalse(options.isWriteLongsAsStrings(), "writeLongsAsStrings(false) should disable the option");
    }

    @Test
    void writeLongsAsStrings_multipleCalls_lastCallWins() {
        // given – a fresh builder
        // first call
        builder.writeLongsAsStrings(true);
        // when – call again with the opposite value
        builder.writeLongsAsStrings(false);
        WriteOptions options = builder.build();
        // then – the final state reflects the last invocation
        assertFalse(options.isWriteLongsAsStrings(), "The last call to writeLongsAsStrings should determine the final setting");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the true/false values.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "writeLongsAsStrings({0}) should store {0}")
    @MethodSource("booleanProvider")
    void writeLongsAsStrings_setsFlagAccordingToParameter(boolean flag) {
        // when – invoke the method with the supplied flag
        WriteOptionsBuilder returned = builder.writeLongsAsStrings(flag);
        // then – the builder should return itself (fluent API)
        assertSame(builder, returned, "writeLongsAsStrings should return the same builder instance for chaining");
        // and – the built options must reflect the flag
        WriteOptions options = builder.build();
        assertEquals(flag, options.isWriteLongsAsStrings(), "The built WriteOptions must report the same flag value that was set");
    }

    /* -------------------------------------------------------------
     *  Explicit test for the default value (no method call).
     * ------------------------------------------------------------- */
    @Test
    void writeLongsAsStrings_defaultIsFalse() {
        // given – a fresh builder (no call to writeLongsAsStrings)
        // when – we build the options
        WriteOptions options = builder.build();
        // then – the default flag must be false
        assertFalse(options.isWriteLongsAsStrings(), "The default value of writeLongsAsStrings should be false");
    }

    /* -------------------------------------------------------------
     *  Additional chaining test – ensure fluent calls can be chained
     *  without losing state.
     * ------------------------------------------------------------- */
    @Test
    void writeLongsAsStrings_chainingMultipleCalls_preservesLastValue() {
        // when – chain two calls
        builder.writeLongsAsStrings(true).writeLongsAsStrings(false);
        WriteOptions options = builder.build();
        // then – the stored value must be the last one (false)
        assertFalse(options.isWriteLongsAsStrings(), "Chained calls should result in the last supplied value being stored");
    }
}