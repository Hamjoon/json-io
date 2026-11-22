package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class WriteOptionsBuilder_forceMapOutputAsTwoArrays_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the builder reference; helps GC in larger suites.
        builder = null;
    }

    private static Stream<Boolean> booleanValues() {
        return Stream.of(Boolean.TRUE, Boolean.FALSE);
    }

    @Test
    void forceMapOutputAsTwoArrays_true_isReflectedInBuiltOptions() {
        // GIVEN a builder with the flag set to true
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(true);
        // THEN the method must return the same builder (fluent API)
        assertSame(builder, returned, "Method should return the same builder instance");
        // WHEN the options are built
        WriteOptions opts = builder.build();
        // THEN the flag should be true
        assertTrue(opts.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays should be true after setting it to true");
    }

    @Test
    void forceMapOutputAsTwoArrays_false_isReflectedInBuiltOptions() {
        // GIVEN a builder with the flag set to false (explicitly)
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(false);
        assertSame(builder, returned, "Method should return the same builder instance");
        // WHEN the options are built
        WriteOptions opts = builder.build();
        // THEN the flag should be false
        assertFalse(opts.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays should be false after setting it to false");
    }

    @Test
    void forceMapOutputAsTwoArrays_default_isFalse() {
        // GIVEN a brand‑new builder (no explicit call)
        // WHEN the options are built
        WriteOptions opts = builder.build();
        // THEN the default value should be false as documented
        assertFalse(opts.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays should be false by default");
    }

    @ParameterizedTest
    @MethodSource("booleanValues")
    void parameterized_settingFlag_reflectedInOptions(boolean value) {
        // WHEN we set the flag using the supplied boolean
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(value);
        assertSame(builder, returned, "Method should return the same builder instance");
        // AND build the options
        WriteOptions opts = builder.build();
        // THEN the options must expose the same value
        assertEquals(value, opts.isForceMapOutputAsTwoArrays(), "Options should reflect the value set via forceMapOutputAsTwoArrays");
    }

    @Test
    void successiveCalls_overwritePreviousValue_andReturnSameBuilder() {
        // First call sets true
        WriteOptionsBuilder afterFirst = builder.forceMapOutputAsTwoArrays(true);
        assertSame(builder, afterFirst, "First call must return the same builder");
        // Second call sets false
        WriteOptionsBuilder afterSecond = builder.forceMapOutputAsTwoArrays(false);
        assertSame(builder, afterSecond, "Second call must also return the same builder");
        // Build and verify final state
        WriteOptions opts = builder.build();
        assertFalse(opts.isForceMapOutputAsTwoArrays(), "After overwriting, the final flag value should be false");
    }

    @Test
    void successiveCalls_sameValue_multipleTimes_returnsSameBuilder_andKeepsValue() {
        // Call true twice
        WriteOptionsBuilder first = builder.forceMapOutputAsTwoArrays(true);
        WriteOptionsBuilder second = builder.forceMapOutputAsTwoArrays(true);
        assertSame(builder, first, "First call returns same builder");
        assertSame(builder, second, "Second call returns same builder");
        WriteOptions opts = builder.build();
        assertTrue(opts.isForceMapOutputAsTwoArrays(), "Flag should remain true after setting true twice");
    }

    @Test
    void fluentChaining_withPrettyPrint_retainsBothSettings() {
        // Chain two different builder methods
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(true).prettyPrint(true);
        // The returned instance must still be the original builder
        assertSame(builder, returned, "Chained calls must return the same builder instance");
        // Build and verify both flags
        WriteOptions opts = builder.build();
        assertAll("Both options should be set", () -> assertTrue(opts.isForceMapOutputAsTwoArrays(), "forceMapOutputAsTwoArrays should be true after chaining"), () -> assertTrue(opts.isPrettyPrint(), "prettyPrint should be true after chaining"));
    }

    @Test
    void settingFalseWhenAlreadyFalse_doesNotChangeState_butReturnsBuilder() {
        // Builder starts with default false
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(false);
        assertSame(builder, returned, "Method should still return the same builder");
        // Build and verify still false
        WriteOptions opts = builder.build();
        assertFalse(opts.isForceMapOutputAsTwoArrays(), "Flag should remain false when set to false explicitly");
    }
}
