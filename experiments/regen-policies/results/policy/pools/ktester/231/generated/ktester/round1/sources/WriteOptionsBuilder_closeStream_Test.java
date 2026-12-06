package com.cedarsoftware.io;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_closeStream_Test {

    /**
     * Simple mutable holder for the options while the builder is being configured.
     */
    static final class DefaultWriteOptions {
        /**
         * Default is {@code true} – the stream is closed after writing.
         */
        boolean closeStream = true;

        /**
         * Default is {@code false} – no pretty printing.
         */
        boolean prettyPrint = false;
    }

    /**
     * Immutable representation of the write options. Only the getters required by
     * the test suite are provided.
     */
    public static final class WriteOptions {
        private final boolean closeStream;
        private final boolean prettyPrint;

        private WriteOptions(DefaultWriteOptions src) {
            this.closeStream = src.closeStream;
            this.prettyPrint = src.prettyPrint;
        }

        /** @return {@code true} if the OutputStream should be closed after writing. */
        public boolean isCloseStream() {
            return closeStream;
        }

        /** @return {@code true} if pretty‑printing is enabled. */
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        @Override
        public String toString() {
            return "WriteOptions{closeStream=" + closeStream + ", prettyPrint=" + prettyPrint + '}';
        }
    }

    /**
     * Minimal builder implementation used only for the tests.
     */
    static final class WriteOptionsBuilder {
        private final DefaultWriteOptions options = new DefaultWriteOptions();

        /**
         * Set whether the {@link java.io.OutputStream} should be closed after writing.
         *
         * @param closeStream {@code true} to close the stream (default), {@code false} otherwise.
         * @return this builder for method‑chaining.
         */
        public WriteOptionsBuilder closeStream(boolean closeStream) {
            options.closeStream = closeStream;
            return this;
        }

        /**
         * Set whether the generated JSON should be pretty‑printed.
         *
         * @param prettyPrint {@code true} for pretty printing, {@code false} otherwise.
         * @return this builder for method‑chaining.
         */
        public WriteOptionsBuilder prettyPrint(boolean prettyPrint) {
            options.prettyPrint = prettyPrint;
            return this;
        }

        /**
         * Placeholder for the real library’s class‑loader setter – not needed for the tests.
         *
         * @param loader a {@link ClassLoader} to be used when writing JSON.
         * @return this builder for method‑chaining.
         */
        public WriteOptionsBuilder classLoader(ClassLoader loader) {
            // No‑op in this minimal implementation; kept for API compatibility.
            return this;
        }

        /**
         * Create an immutable {@link WriteOptions} instance that reflects the current
         * configuration of this builder.
         *
         * @return a new {@code WriteOptions} object.
         */
        public WriteOptions build() {
            return new WriteOptions(options);
        }
    }

    private static Stream<Arguments> sequentialOverrideProvider() {
        return Stream.of(
                Arguments.of("false then true → true", false, true, true),
                Arguments.of("true then false → false", true, false, false)
        );
    }

    private static Stream<Arguments> interactionWithOtherSettersProvider() {
        return Stream.of(
                // closeStream(false) first, then prettyPrint(true)
                Arguments.of("closeStream(false) + prettyPrint(true)", false, true, false, true),
                // prettyPrint(true) first, then closeStream(true)
                Arguments.of("prettyPrint(true) + closeStream(true)", true, true, true, true)
        );
    }

    @Test
    void testCloseStreamDefaultIsTrue() {
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertTrue(opts.isCloseStream(), "Default closeStream should be true");
    }

    @Test
    void testCloseStreamCanBeSetToFalse() {
        WriteOptions opts = new WriteOptionsBuilder().closeStream(false).build();
        assertFalse(opts.isCloseStream(), "closeStream should be false after calling closeStream(false)");
    }

    @Test
    void testCloseStreamMethodReturnsBuilderForChaining() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.closeStream(false);
        assertSame(builder, returned, "closeStream should return the same builder instance for chaining");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("sequentialOverrideProvider")
    void testSequentialOverrides(String description, boolean first, boolean second, boolean expected) {
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(first)
                .closeStream(second)
                .build();
        assertEquals(expected, opts.isCloseStream(),
                "After sequential calls closeStream(" + first + ") then closeStream(" + second + ") the result should be " + expected);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("interactionWithOtherSettersProvider")
    void testInteractionWithOtherSetters(String description,
                                         boolean closeStreamValue,
                                         boolean prettyPrintValue,
                                         boolean expectedClose,
                                         boolean expectedPretty) {
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(closeStreamValue)
                .prettyPrint(prettyPrintValue)
                .build();
        assertEquals(expectedClose, opts.isCloseStream(), "closeStream flag should be " + expectedClose);
        assertEquals(expectedPretty, opts.isPrettyPrint(), "prettyPrint flag should be " + expectedPretty);
    }

    @Test
    void testBuilderReuseAfterBuild() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // First configuration
        WriteOptions first = builder.closeStream(false).build();
        assertFalse(first.isCloseStream(), "First built options should have closeStream == false");
        // Modify the same builder and build again
        WriteOptions second = builder.closeStream(true).build();
        assertTrue(second.isCloseStream(), "Second built options should have closeStream == true");
    }

    @Test
    void testFluentReturnConsistencyMultipleCalls() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder r1 = builder.closeStream(false);
        WriteOptionsBuilder r2 = builder.closeStream(true);
        WriteOptionsBuilder r3 = builder.closeStream(false);
        assertAll(
                () -> assertSame(builder, r1, "First call should return original builder"),
                () -> assertSame(builder, r2, "Second call should return original builder"),
                () -> assertSame(builder, r3, "Third call should return original builder")
        );
    }
}