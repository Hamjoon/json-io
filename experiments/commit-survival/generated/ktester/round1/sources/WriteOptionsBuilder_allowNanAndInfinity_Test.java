package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
// instances for parameterized tests. Import it so the calls in `sequenceProvider()` compile.
import static org.junit.jupiter.params.provider.Arguments.arguments;

class WriteOptionsBuilder_allowNanAndInfinity_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        builder = null;
    }

    /**
     * Helper that applies a sequence of boolean values to the builder.
     *
     * @param values ordered list of values to pass to {@code allowNanAndInfinity}
     */
    private void applySequence(List<Boolean> values) {
        for (Boolean v : values) {
            builder.allowNanAndInfinity(v);
        }
    }

    static Stream<Arguments> sequenceProvider() {
        return Stream.of(// false -> true  (should end up true)
        arguments(List.of(false, true), true, "false then true should result in true"), // true -> false -> true (should end up true)
        arguments(List.of(true, false, true), true, "alternating values ending with true"), // true -> true (should stay true)
        arguments(List.of(true, true), true, "multiple true values keep flag true"), // false -> false (should stay false)
        arguments(List.of(false, false), false, "multiple false values keep flag false"));
    }

    @Test
    void allowNanAndInfinity_true_isPropagatedToOptions() {
        // GIVEN – a builder (already created in @BeforeEach)
        // WHEN – the flag is set to true
        WriteOptionsBuilder returned = builder.allowNanAndInfinity(true);
        // THEN – the builder returns itself (fluent API)
        assertSame(builder, returned, "allowNanAndInfinity should return the same builder instance");
        // AND – the built WriteOptions reflects the change
        WriteOptions options = builder.build();
        assertTrue(options.isAllowNanAndInfinity(), "WriteOptions should report allowNanAndInfinity == true after setting it to true");
    }

    @Test
    void allowNanAndInfinity_false_isPropagatedToOptions() {
        // GIVEN – a builder with the default value (false)
        // WHEN – the flag is explicitly set to false
        WriteOptionsBuilder returned = builder.allowNanAndInfinity(false);
        // THEN – the builder returns itself
        assertSame(builder, returned, "allowNanAndInfinity should return the same builder instance");
        // AND – the built WriteOptions reflects the change (still false)
        WriteOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "WriteOptions should report allowNanAndInfinity == false after setting it to false");
    }

    @Test
    void allowNanAndInfinity_multipleCalls_lastValueWins() {
        // GIVEN – a builder
        builder.allowNanAndInfinity(true);
        // WHEN – the flag is changed again
        builder.allowNanAndInfinity(false);
        // THEN – the final built options contain the last value (false)
        WriteOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "The last call to allowNanAndInfinity should determine the final state");
    }

    @Test
    void defaultFlag_isFalse_whenMethodNeverCalled() {
        // No call to allowNanAndInfinity()
        WriteOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "Default value of allowNanAndInfinity should be false");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("sequenceProvider")
    void allowNanAndInfinity_sequenceTests(List<Boolean> sequence, boolean expected, String description) {
        applySequence(sequence);
        WriteOptions options = builder.build();
        assertEquals(expected, options.isAllowNanAndInfinity(), "After sequence " + sequence + " expected flag = " + expected);
    }

    @Test
    void allowNanAndInfinity_chainingWithPrettyPrint_lastCallWins() {
        // Chain several methods; ensure the flag reflects the last allowNanAndInfinity call.
        builder.prettyPrint(true).allowNanAndInfinity(true).prettyPrint(false).allowNanAndInfinity(false);
        WriteOptions options = builder.build();
        assertFalse(options.isAllowNanAndInfinity(), "The final allowNanAndInfinity call (false) should win despite other chained calls");
    }

    @Test
    void multipleBuilders_maintainIndependentState() {
        WriteOptionsBuilder builder1 = new WriteOptionsBuilder();
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        // Builder1 enables the flag
        builder1.allowNanAndInfinity(true);
        // Builder2 never touches the flag (should stay default false)
        WriteOptions options1 = builder1.build();
        WriteOptions options2 = builder2.build();
        assertTrue(options1.isAllowNanAndInfinity(), "builder1 should have flag true");
        assertFalse(options2.isAllowNanAndInfinity(), "builder2 should retain default flag false");
    }
}
