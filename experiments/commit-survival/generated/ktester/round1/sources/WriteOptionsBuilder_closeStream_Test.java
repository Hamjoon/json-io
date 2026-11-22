package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_closeStream_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh builder instance
        builder = new WriteOptionsBuilder();
    }

    /**
     * Supplies combinations of input flag values and the expected result after {@code build()}.
     */
    private static Stream<Arguments> closeStreamValuesProvider() {
        return Stream.of(// set to false, expect false
        Arguments.of(false, false), // set to true, expect true (default is also true, but we test explicit true)
        Arguments.of(true, true));
    }

    @Test
    void closeStream_true_setsFlagAndReturnsSameBuilder() {
        // given – a fresh builder (default closeStream = true)
        // when
        WriteOptionsBuilder returned = builder.closeStream(true);
        // then – the builder instance is returned (fluent API)
        assertSame(builder, returned, "closeStream should return the same builder instance");
        // and – the built options reflect the flag we set
        WriteOptions options = builder.build();
        assertTrue(options.isCloseStream(), "When closeStream(true) is called, the built WriteOptions should report true");
    }

    @Test
    void closeStream_false_overwritesDefaultAndReturnsSameBuilder() {
        // given – a fresh builder (default closeStream = true)
        // when
        WriteOptionsBuilder returned = builder.closeStream(false);
        // then – the builder instance is returned
        assertSame(builder, returned, "closeStream should return the same builder instance");
        // and – the built options now report false
        WriteOptions options = builder.build();
        assertFalse(options.isCloseStream(), "When closeStream(false) is called, the built WriteOptions should report false");
    }

    @Test
    void closeStream_canBeCalledMultipleTimes_andKeepsLastValue() {
        // given – a builder with default true
        // explicit true (no change)
        builder.closeStream(true);
        // when – set to false and then back to true
        builder.closeStream(false);
        builder.closeStream(true);
        // then – the last call wins
        WriteOptions options = builder.build();
        assertTrue(options.isCloseStream(), "The last call to closeStream(true) should set the flag back to true");
    }

    /**
     * Verify the default value of the closeStream flag when a new builder is created.
     */
    @Test
    void closeStream_default_isTrue() {
        WriteOptions options = builder.build();
        assertTrue(options.isCloseStream(), "A freshly created WriteOptionsBuilder should have closeStream default to true");
    }

    /**
     * Parameterized test covering setting the flag to true or false and ensuring the
     * built {@link WriteOptions} reflects the supplied value.
     */
    @ParameterizedTest(name = "{index}: closeStream({0}) => expected {1}")
    @MethodSource("closeStreamValuesProvider")
    void closeStream_setValues_andReturnsSameBuilder(boolean inputValue, boolean expectedAfterBuild) {
        // when – set the flag
        WriteOptionsBuilder returned = builder.closeStream(inputValue);
        // then – the builder instance is returned (fluent API)
        assertSame(builder, returned, "closeStream should return the same builder instance for chaining");
        // and – the built options reflect the supplied value
        WriteOptions options = builder.build();
        assertEquals(expectedAfterBuild, options.isCloseStream(), () -> "After closeStream(" + inputValue + "), isCloseStream() should be " + expectedAfterBuild);
    }

    /**
     * Verify that multiple calls to {@code closeStream} keep the last supplied value.
     */
    @Test
    void closeStream_multipleCalls_lastOneWins() {
        // given – default true, then false, then true again
        builder.closeStream(true);
        builder.closeStream(false);
        builder.closeStream(true);
        // when – build options
        WriteOptions options = builder.build();
        // then – the last call (true) wins
        assertTrue(options.isCloseStream(), "The last invocation of closeStream(true) should set the flag back to true");
    }

    /**
     * Ensure that {@code closeStream(false)} can be chained with another builder method
     * (e.g., {@code prettyPrint(true)}) and that the flag remains false.
     */
    @Test
    void closeStream_chaining_withPrettyPrint_retainsFlag() {
        // when – chain closeStream with prettyPrint
        WriteOptionsBuilder returned = builder.closeStream(false).prettyPrint(true);
        // then – the same builder instance is returned throughout the chain
        assertSame(builder, returned, "Chaining should continue to return the original builder instance");
        // and – the closeStream flag is still false after the chain
        WriteOptions options = builder.build();
        assertFalse(options.isCloseStream(), "After chaining closeStream(false) with prettyPrint(true), isCloseStream() should remain false");
    }
}
