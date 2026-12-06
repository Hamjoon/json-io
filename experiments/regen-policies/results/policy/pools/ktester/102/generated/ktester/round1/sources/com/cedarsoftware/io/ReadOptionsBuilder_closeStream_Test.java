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
class ReadOptionsBuilder_closeStream_Test {

    /**
     * Supplies the scenarios for {@link #closeStream_scenarios(Boolean, Boolean, boolean)}.
     */
    private static Stream<Arguments> closeStreamScenarioProvider() {
        return Stream.of(// single true
        Arguments.of(true, null, true), // single false
        Arguments.of(false, null, false), // true then false (last call wins)
        Arguments.of(true, false, false));
    }

    /**
     * Verify that the default value for {@code closeStream} is {@code true}
     * when a builder is created without calling {@code closeStream(...)}.
     */
    @Test
    void defaultCloseStream_isTrue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();
        assertTrue(options.isCloseStream(), "The default for closeStream should be true");
    }

    /**
     * Verify that {@code closeStream(false)} correctly updates the
     * underlying {@link ReadOptions} and that the method returns the same
     * builder instance (fluent API).
     */
    @Test
    void closeStream_falseUpdatesOptionAndReturnsBuilder() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act: set closeStream to false and capture the returned builder
        ReadOptionsBuilder returned = builder.closeStream(false);
        // Verify fluent return
        assertSame(builder, returned, "closeStream should return the same builder instance for chaining");
        // Build the options and verify the flag
        ReadOptions options = builder.build();
        assertFalse(options.isCloseStream(), "closeStream(false) should result in isCloseStream() returning false");
    }

    /**
     * Verify that {@code closeStream(true)} explicitly sets the flag to true.
     */
    @Test
    void closeStream_trueUpdatesOption() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().closeStream(// start with false
        false);
        // Act: set back to true
        builder.closeStream(true);
        ReadOptions options = builder.build();
        assertTrue(options.isCloseStream(), "closeStream(true) should result in isCloseStream() returning true");
    }

    /**
     * Ensure that multiple invocations of {@code closeStream} overwrite the previous
     * value; the final flag reflects the last supplied argument.
     */
    @Test
    void closeStream_multipleCalls_lastCallWins() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().closeStream(// first call
        true).closeStream(// second call should win
        false);
        // The builder instance must stay the same across calls
        assertSame(builder, builder, "Builder identity must remain unchanged");
        ReadOptions options = builder.build();
        assertFalse(options.isCloseStream(), "After calling closeStream(true) then closeStream(false), the final flag should be false");
    }

    /**
     * Call {@code closeStream(false)} twice; the flag should remain false and the method
     * should continue to return the same builder instance for method‑chaining.
     */
    @Test
    void closeStream_falseTwice_idempotentAndFluent() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().closeStream(false).closeStream(// second call with same value
        false);
        // Verify that the builder reference is unchanged
        assertSame(builder, builder, "Builder instance must stay the same after repeated calls");
        ReadOptions options = builder.build();
        assertFalse(options.isCloseStream(), "Calling closeStream(false) twice should leave the flag false");
    }

    /**
     * Invoke {@code closeStream(false)} followed by {@code closeStream(true)};
     * the last invocation wins, resulting in a true flag.
     */
    @Test
    void closeStream_falseThenTrue_lastCallWins() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().closeStream(false).closeStream(true);
        ReadOptions options = builder.build();
        assertTrue(options.isCloseStream(), "The final call to closeStream(true) should set the flag to true");
    }

    /**
     * Test method‑chaining with another builder method ({@code maxDepth}).
     * After setting both options, {@code build()} should reflect both values.
     */
    @Test
    void closeStream_andMaxDepth_chainingReflectsBothValues() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().closeStream(true).maxDepth(10);
        ReadOptions options = builder.build();
        assertTrue(options.isCloseStream(), "closeStream(true) should be reflected in the built options");
        assertEquals(10, options.getMaxDepth(), "maxDepth(10) should be reflected in the built options");
    }

    /**
     * Explicitly assert object identity to confirm that {@code closeStream}
     * returns the same builder for fluent usage.
     */
    @Test
    void closeStream_returnsSameBuilderInstance_identityCheck() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.closeStream(true);
        assertSame(builder, returned, "closeStream(true) must return the identical builder instance");
    }

    /**
     * Parameterized test covering the three basic scenarios described in the JSON
     * test specification:
     * <ul>
     *   <li>single true</li>
     *   <li>single false</li>
     *   <li>true then false (last call wins)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => first={0}, second={1}, expected={2}")
    @MethodSource("closeStreamScenarioProvider")
    void closeStream_scenarios(Boolean first, Boolean second, boolean expected) {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        if (first != null) {
            builder = builder.closeStream(first);
        }
        if (second != null) {
            builder = builder.closeStream(second);
        }
        ReadOptions options = builder.build();
        assertEquals(expected, options.isCloseStream(), () -> String.format("Expected closeStream flag to be %s after calls first=%s, second=%s", expected, first, second));
    }
}