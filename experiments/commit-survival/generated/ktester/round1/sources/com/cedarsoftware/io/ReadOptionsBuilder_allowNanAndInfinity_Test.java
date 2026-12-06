package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_allowNanAndInfinity_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        builder = null;
    }

    /**
     * Provides a stream of arguments:
     * <ul>
     *   <li>description – for readability in test reports</li>
     *   <li>boolean[] – sequence of values passed to {@code allowNanAndInfinity}</li>
     *   <li>expected – final value that {@link ReadOptions#isAllowNanAndInfinity()} should report</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> allowNanAndInfinityScenarios() {
        return Stream.of(// Default – method never called, should stay false
        arguments("default value (no invocation)", new boolean[] {}, false), // Single true
        arguments("single true", new boolean[] { true }, true), // Single false (explicitly set)
        arguments("single false", new boolean[] { false }, false), // true then false – last call wins
        arguments("true then false", new boolean[] { true, false }, false), // false then true – last call wins
        arguments("false then true", new boolean[] { false, true }, true), // true then true – idempotent, stays true
        arguments("true then true (idempotent)", new boolean[] { true, true }, true), // false then false – idempotent, stays false
        arguments("false then false (idempotent)", new boolean[] { false, false }, false));
    }

    @Test
    void allowNanAndInfinity_true_isReflectedInBuiltOptions() {
        // given
        boolean expected = true;
        // when
        builder.allowNanAndInfinity(expected);
        ReadOptions options = builder.build();
        // then
        assertTrue(options.isAllowNanAndInfinity(), "ReadOptions should report allowNanAndInfinity as true after setting it to true");
    }

    @Test
    void allowNanAndInfinity_false_isReflectedInBuiltOptions() {
        // given
        boolean expected = false;
        // when
        builder.allowNanAndInfinity(expected);
        ReadOptions options = builder.build();
        // then
        assertFalse(options.isAllowNanAndInfinity(), "ReadOptions should report allowNanAndInfinity as false after setting it to false");
    }

    @Test
    void allowNanAndInfinity_returnsSameBuilderInstance() {
        // when
        ReadOptionsBuilder returned = builder.allowNanAndInfinity(true);
        // then
        assertSame(builder, returned, "allowNanAndInfinity should return the same builder instance to allow fluent chaining");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("allowNanAndInfinityScenarios")
    void allowNanAndInfinity_sequentialCalls_reflectsLastValue(String description, boolean[] sequence, boolean expected) {
        // Apply each value in the provided sequence to the builder
        for (boolean value : sequence) {
            builder.allowNanAndInfinity(value);
        }
        // Build the options and verify the final flag
        ReadOptions options = builder.build();
        assertEquals(expected, options.isAllowNanAndInfinity(), () -> String.format("After sequence %s, expected isAllowNanAndInfinity() == %s", java.util.Arrays.toString(sequence), expected));
    }

    @Test
    void allowNanAndInfinity_onNullBuilder_throwsNullPointerException() {
        // Arrange
        ReadOptionsBuilder nullBuilder = null;
        // Act & Assert
        Executable call = () -> nullBuilder.allowNanAndInfinity(true);
        assertThrows(NullPointerException.class, call, "Calling allowNanAndInfinity on a null builder reference should throw NullPointerException");
    }
}
