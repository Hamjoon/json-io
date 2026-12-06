package com.cedarsoftware.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_closeStream_Test {

    private WriteOptionsBuilder builder;

    /**
     *  The default values – match the library's defaults.
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.CsvSource;
     * import org.junit.jupiter.api.extension.ExtendWith;
     */
    private static final boolean DEFAULT_CLOSE_STREAM = true;

    private static final boolean DEFAULT_PRETTY_PRINT = false;

    private static final boolean DEFAULT_SHORT_META_KEYS = false;

    /**
     * Builder state
     */
    private boolean closeStream = DEFAULT_CLOSE_STREAM;

    private boolean prettyPrint = DEFAULT_PRETTY_PRINT;

    private boolean shortMetaKeys = DEFAULT_SHORT_META_KEYS;

    /**
     * Simple immutable holder for the write‑options selected via the builder.
     * Only the getters required by the test suite are provided.
     */
    public static final class WriteOptions {

        private final boolean closeStream;

        private final boolean prettyPrint;

        private final boolean shortMetaKeys;

        private WriteOptions(boolean closeStream, boolean prettyPrint, boolean shortMetaKeys) {
            this.closeStream = closeStream;
            this.prettyPrint = prettyPrint;
            this.shortMetaKeys = shortMetaKeys;
        }

        /**
         * @return {@code true} if the OutputStream should be closed after writing.
         */
        public boolean isCloseStream() {
            return closeStream;
        }

        /**
         * @return {@code true} if pretty‑print is enabled.
         */
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        /**
         * @return {@code true} if short meta‑keys are enabled.
         */
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        // Optional: a helpful toString for debugging
        @Override
        public String toString() {
            return "WriteOptions{" + "closeStream=" + closeStream + ", prettyPrint=" + prettyPrint + ", shortMetaKeys=" + shortMetaKeys + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for each test to avoid cross‑test interference
        builder = new WriteOptionsBuilder();
    }

    // Example of a method source for a sequence of calls – not used directly now
    static Stream<Arguments> closeStreamSequenceProvider() {
        return Stream.of(Arguments.of(new boolean[] { true, false }, false), Arguments.of(new boolean[] { false, true, true }, true));
    }

    /**
     * Build an immutable {@link WriteOptions} instance reflecting the
     * current configuration of this builder.
     *
     * @return a new {@link WriteOptions} object.
     */
    public WriteOptions build() {
        return new WriteOptions(closeStream, prettyPrint, shortMetaKeys);
    }

    /* --------------------------------------------------------------
     *  Basic functionality (single call)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "closeStream({0}) should result in isCloseStream() == {0}")
//     @CsvSource({ "true", "false" })
//     void closeStreamSingleCall_setsFlagCorrectly(boolean value) {
//         // when
//         WriteOptionsBuilder returned = builder.closeStream(value);
//         WriteOptions options = builder.build();
//         // then
//         assertSame(builder, returned, "Method should return the same builder for chaining");
//         assertEquals(value, options.isCloseStream(), "Built WriteOptions should reflect the value passed to closeStream()");
//     }

    /* --------------------------------------------------------------
     *  Default behavior (no call)
     * -------------------------------------------------------------- */
//     @Test
//     void closeStreamDefault_isTrue() {
//         WriteOptions options = builder.build();
//         assertTrue(options.isCloseStream(), "Default closeStream flag should be true as defined in DefaultWriteOptions");
//     }

    /* --------------------------------------------------------------
     *  Idempotent calls (same value repeatedly)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "Idempotent closeStream({0}) calls")
//     @CsvSource({ "true", "false" })
//     void closeStreamIdempotentCalls_returnSameBuilderAndFlagUnchanged(boolean value) {
//         // first call
//         WriteOptionsBuilder firstReturned = builder.closeStream(value);
//         // second call with the same value
//         WriteOptionsBuilder secondReturned = builder.closeStream(value);
//         WriteOptions options = builder.build();
//         assertSame(builder, firstReturned, "First call should return the same builder");
//         assertSame(builder, secondReturned, "Second call should also return the same builder");
//         assertEquals(value, options.isCloseStream(), "Flag should remain the value supplied in the idempotent calls");
//     }

    /* --------------------------------------------------------------
     *  Successive calls – last value wins
     * -------------------------------------------------------------- */
//     @Test
//     void closeStreamSuccessiveCalls_lastValueWins() {
//         // first set to true, then to false
//         builder.closeStream(true);
//         WriteOptionsBuilder returnedSecond = builder.closeStream(false);
//         WriteOptions options = builder.build();
//         assertSame(builder, returnedSecond, "Method should keep returning the same builder");
//         assertFalse(options.isCloseStream(), "After successive calls the last supplied value (false) should be in effect");
//     }

    /* --------------------------------------------------------------
     *  Mutability after build – builder can be reused
     * -------------------------------------------------------------- */
//     @Test
//     void closeStreamCanBeChangedAfterBuild() {
//         // first configuration
//         builder.closeStream(false);
//         WriteOptions first = builder.build();
//         assertFalse(first.isCloseStream(), "First build should reflect false");
//         // change after first build
//         WriteOptionsBuilder returned = builder.closeStream(true);
//         WriteOptions second = builder.build();
//         assertSame(builder, returned, "Builder should still be the same instance after build");
//         assertTrue(second.isCloseStream(), "Second build should reflect the updated true value");
//     }

    /* --------------------------------------------------------------
     *  Interaction with other options – ensure isolation
     * -------------------------------------------------------------- */
//     @Test
//     void closeStreamDoesNotAffectOtherOptions() {
//         // Change only closeStream
//         builder.closeStream(false);
//         WriteOptions options = builder.build();
//         // Verify unrelated defaults remain unchanged
//         assertFalse(options.isCloseStream(), "closeStream should be false as set");
//         assertEquals(DEFAULT_PRETTY_PRINT, options.isPrettyPrint(), "prettyPrint should remain its default false");
//         assertEquals(DEFAULT_SHORT_META_KEYS, options.isShortMetaKeys(), "shortMetaKeys should remain its default false");
//     }

//     @ParameterizedTest
//     @MethodSource("closeStreamSequenceProvider")
//     void closeStreamSequence_overwritesPreviousValues(boolean[] sequence, boolean expectedFinal) {
//         for (boolean val : sequence) {
//             builder.closeStream(val);
//         }
//         WriteOptions options = builder.build();
//         assertEquals(expectedFinal, options.isCloseStream(), "Final flag should match the last value in the sequence");
//     }
}