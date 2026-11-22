package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ReadOptionsBuilder_allowNanAndInfinity_Test {

    /**
     * Simple holder for toggle test data.
     */
    private static class ToggleScenario {

        final boolean first;

        final boolean second;

        final boolean expected;

        ToggleScenario(boolean first, boolean second, boolean expected) {
            this.first = first;
            this.second = second;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return String.format("%s→%s => %s", first, second, expected);
        }
    }

    private static Stream<ToggleScenario> toggleScenarios() {
        return Stream.of(new ToggleScenario(false, true, true), new ToggleScenario(true, false, false));
    }

    @Test
    void defaultAllowNanAndInfinity_isFalse() {
        ReadOptions options = new ReadOptionsBuilder().build();
        assertFalse(options.isAllowNanAndInfinity(), "By default, allowNanAndInfinity should be false according to the specification.");
    }

    @Test
    void allowNanAndInfinity_trueIsReflectedInBuiltOptions() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.allowNanAndInfinity(true);
        // verify fluent API
        assertSame(builder, returned, "allowNanAndInfinity should return the same builder instance for chaining.");
        ReadOptions options = builder.build();
        assertTrue(options.isAllowNanAndInfinity(), "Calling allowNanAndInfinity(true) should enable the flag in the resulting ReadOptions.");
    }

    @Test
    void allowNanAndInfinity_falseOverridesPreviousTrue() {
        ReadOptions options = new ReadOptionsBuilder().allowNanAndInfinity(// set true first
        true).allowNanAndInfinity(// then set false
        false).build();
        assertFalse(options.isAllowNanAndInfinity(), "The last call to allowNanAndInfinity should determine the final flag value.");
    }

    @Test
    void allowNanAndInfinity_canBeSetExplicitlyToFalse() {
        ReadOptions options = new ReadOptionsBuilder().allowNanAndInfinity(false).build();
        assertFalse(options.isAllowNanAndInfinity(), "Explicitly setting allowNanAndInfinity(false) should keep the flag disabled.");
    }

    @Test
    void allowNanAndInfinity_falseIsReflectedInBuiltOptions() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.allowNanAndInfinity(false);
        assertSame(builder, returned, "Fluent API must return the original builder.");
        ReadOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "Calling allowNanAndInfinity(false) should keep the flag disabled.");
    }

    @Test
    void allowNanAndInfinity_trueOverridesPreviousFalse() {
        ReadOptions options = new ReadOptionsBuilder().allowNanAndInfinity(// set false first
        false).allowNanAndInfinity(// then set true
        true).build();
        assertTrue(options.isAllowNanAndInfinity(), "The last call to allowNanAndInfinity should determine the final flag value.");
    }

    @Test
    void allowNanAndInfinity_idempotentTrue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder first = builder.allowNanAndInfinity(true);
        ReadOptionsBuilder second = builder.allowNanAndInfinity(true);
        assertSame(builder, first, "First call must return the original builder.");
        assertSame(builder, second, "Second call must also return the original builder.");
        ReadOptions options = builder.build();
        assertTrue(options.isAllowNanAndInfinity(), "Calling allowNanAndInfinity(true) twice should leave the flag true.");
    }

    @Test
    void allowNanAndInfinity_idempotentFalse() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder first = builder.allowNanAndInfinity(false);
        ReadOptionsBuilder second = builder.allowNanAndInfinity(false);
        assertSame(builder, first, "First call must return the original builder.");
        assertSame(builder, second, "Second call must also return the original builder.");
        ReadOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "Calling allowNanAndInfinity(false) twice should leave the flag false.");
    }

    @Test
    void allowNanAndInfinity_interleavedWithOtherOption() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // first enable
        builder.allowNanAndInfinity(true);
        // invoke another builder method – maxDepth – and keep the returned instance
        ReadOptionsBuilder afterMaxDepth = builder.maxDepth(5);
        assertSame(builder, afterMaxDepth, "maxDepth should also follow the fluent API and return the same builder.");
        // now disable
        builder.allowNanAndInfinity(false);
        // final verification
        ReadOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "After interleaving another option, the final allowNanAndInfinity flag must be false.");
    }

    @Test
    void allowNanAndInfinity_buildVerification_true() {
        ReadOptions options = new ReadOptionsBuilder().allowNanAndInfinity(true).build();
        assertTrue(options.isAllowNanAndInfinity(), "Set the flag to true, call build(), and confirm that the resulting ReadOptions reflects true.");
    }

    @Test
    void allowNanAndInfinity_buildVerification_default() {
        ReadOptions options = new ReadOptionsBuilder().build();
        assertFalse(options.isAllowNanAndInfinity(), "Without calling allowNanAndInfinity, build a ReadOptions and verify that the default false value is retained.");
    }

    @ParameterizedTest(name = "toggle from {0} to {1} results in {2}")
    @MethodSource("toggleScenarios")
    void allowNanAndInfinity_toggleSequences(ToggleScenario scenario) {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().allowNanAndInfinity(scenario.first).allowNanAndInfinity(scenario.second);
        ReadOptions options = builder.build();
        assertEquals(scenario.expected, options.isAllowNanAndInfinity(), () -> String.format("After toggling from %s to %s, expected flag to be %s", scenario.first, scenario.second, scenario.expected));
    }
}
