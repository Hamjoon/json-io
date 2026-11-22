package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class WriteOptionsBuilder_prettyPrint_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no accidental reuse
        builder = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> providePrettyPrintSequences() {
        return Stream.of(// true then false -> false
        org.junit.jupiter.params.provider.Arguments.of(new boolean[] { true, false }, false), // false then true -> true
        org.junit.jupiter.params.provider.Arguments.of(new boolean[] { false, true }, true), // false, true, false -> false (last wins)
        org.junit.jupiter.params.provider.Arguments.of(new boolean[] { false, true, false }, false));
    }

    @Test
    void prettyPrintTrue_setsOptionAndReturnsSameBuilder() {
        // given
        // (builder is already created in @BeforeEach)
        // when
        WriteOptionsBuilder returned = builder.prettyPrint(true);
        WriteOptions options = builder.build();
        // then
        assertSame(builder, returned, "prettyPrint should return the same builder instance");
        assertTrue(options.isPrettyPrint(), "prettyPrint(true) should enable pretty‑print in the built options");
    }

    @Test
    void prettyPrintFalse_setsOptionAndReturnsSameBuilder() {
        // given
        // (builder is already created in @BeforeEach)
        // when
        WriteOptionsBuilder returned = builder.prettyPrint(false);
        WriteOptions options = builder.build();
        // then
        assertSame(builder, returned, "prettyPrint should return the same builder instance");
        assertFalse(options.isPrettyPrint(), "prettyPrint(false) should disable pretty‑print in the built options");
    }

    @Test
    void prettyPrint_defaultIsFalse_whenNeverCalled() {
        // No call to prettyPrint()
        WriteOptions options = builder.build();
        assertFalse(options.isPrettyPrint(), "If prettyPrint() is never called, the default value should be false");
    }

    @ParameterizedTest(name = "{index}: sequence={0} => expected={1}")
    @MethodSource("providePrettyPrintSequences")
    void prettyPrint_multipleCalls_usesLastValue(boolean[] sequence, boolean expected) {
        // Apply each call in order
        for (boolean value : sequence) {
            builder.prettyPrint(value);
        }
        WriteOptions options = builder.build();
        assertEquals(expected, options.isPrettyPrint(), () -> "After sequence " + java.util.Arrays.toString(sequence) + " the final prettyPrint flag should be " + expected);
    }

    @Test
    void prettyPrint_trueAlongsideShortMetaKeys_trueBothEnabled() {
        // Set an independent option first
        builder.shortMetaKeys(true);
        // Then enable prettyPrint
        builder.prettyPrint(true);
        WriteOptions options = builder.build();
        assertTrue(options.isShortMetaKeys(), "shortMetaKeys(true) should be retained");
        assertTrue(options.isPrettyPrint(), "prettyPrint(true) should be retained");
    }

    @Test
    void prettyPrint_trueAlongsideShortMetaKeys_falseBothEnabled() {
        // Set shortMetaKeys false explicitly
        builder.shortMetaKeys(false);
        // Enable prettyPrint
        builder.prettyPrint(true);
        WriteOptions options = builder.build();
        assertFalse(options.isShortMetaKeys(), "shortMetaKeys(false) should be retained");
        assertTrue(options.isPrettyPrint(), "prettyPrint(true) should be retained");
    }

    @Test
    void prettyPrint_seriesDoesNotAffectOtherOptions() {
        // Only manipulate prettyPrint multiple times
        builder.prettyPrint(false).prettyPrint(true).prettyPrint(false);
        WriteOptions options = builder.build();
        // Verify prettyPrint reflects the last call
        assertFalse(options.isPrettyPrint(), "The last prettyPrint(false) should win");
        // Verify an unrelated option stays at its default
        assertFalse(options.isShortMetaKeys(), "Unrelated option shortMetaKeys should remain at its default false");
    }
}
