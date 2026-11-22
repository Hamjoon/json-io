package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_skipNullFields_Test {

    /**
     * Instance of the class under test, created fresh for each test method.
     */
    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a brand‑new builder so that state does not leak between tests.
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and makes the intent explicit.
        builder = null;
    }

    /**
     * Provides sequences of {@code skipNullFields} invocations together with the
     * expected final value after {@link WriteOptionsBuilder#build()}.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>A {@link List} of Boolean values – the values passed to successive calls.</li>
     *   <li>The expected boolean result of {@code WriteOptions.isSkipNullFields()}.</li>
     *   <li>A description used only for readability in the test report.</li>
     * </ul>
     */
    private static Stream<Arguments> skipNullFieldsSequences() {
        return Stream.of(// Single‑call cases (already covered by individual tests, but kept for completeness)
        Arguments.of(List.of(true), true, "single true → true"), Arguments.of(List.of(false), false, "single false → false"), // Two‑call sequences – last call wins
        Arguments.of(List.of(true, false), false, "true → false"), Arguments.of(List.of(false, true), true, "false → true"), // Repeated identical calls – flag stays the same
        Arguments.of(List.of(true, true), true, "true → true (idempotent)"), Arguments.of(List.of(false, false), false, "false → false (idempotent)"), // Three‑call sequence from the JSON spec
        Arguments.of(List.of(true, true, false), false, "true → true → false"));
    }

    @Test
    void skipNullFields_true_isReflectedInBuiltOptions() {
        // Act – enable the skip‑null‑fields flag
        WriteOptionsBuilder returned = builder.skipNullFields(true);
        // Assert – the builder should be fluent (return itself)
        assertSame(builder, returned, "skipNullFields(boolean) should return the same WriteOptionsBuilder instance for chaining.");
        // Build the WriteOptions and verify the flag
        WriteOptions options = builder.build();
        assertTrue(options.isSkipNullFields(), "When skipNullFields(true) is called, the built WriteOptions must report true for isSkipNullFields().");
    }

    @Test
    void skipNullFields_false_isReflectedInBuiltOptions() {
        // Act – explicitly disable the flag (default is false, but we set it explicitly)
        builder.skipNullFields(false);
        // Build the WriteOptions and verify the flag
        WriteOptions options = builder.build();
        assertFalse(options.isSkipNullFields(), "When skipNullFields(false) is called, the built WriteOptions must report false for isSkipNullFields().");
    }

    @Test
    void skipNullFields_multipleCalls_lastCallWins() {
        // Act – call the method twice with different values
        builder.skipNullFields(true);
        // last call should win
        builder.skipNullFields(false);
        // Build and verify that the final state reflects the last invocation
        WriteOptions options = builder.build();
        assertFalse(options.isSkipNullFields(), "The last invocation of skipNullFields should determine the final state in the built options.");
    }

    @Test
    void default_skipNullFields_isFalse_whenMethodNeverCalled() {
        // No call to skipNullFields – builder should keep the default (false).
        WriteOptions options = builder.build();
        assertFalse(options.isSkipNullFields(), "The default value of skipNullFields should be false when the method is never invoked.");
    }

    @ParameterizedTest(name = "[{index}] Calls: {2} ⇒ expected skipNullFields={1}")
    @MethodSource("skipNullFieldsSequences")
    void skipNullFields_sequence_isHandledCorrectly(List<Boolean> calls, boolean expected, String description) {
        // Apply each call in order, using the fluent API.
        for (Boolean value : calls) {
            builder.skipNullFields(value);
        }
        // Build the options and assert the final state matches the expectation.
        WriteOptions options = builder.build();
        assertEquals(expected, options.isSkipNullFields(), () -> String.format("Sequence %s should result in isSkipNullFields() == %s", description, expected));
    }
}