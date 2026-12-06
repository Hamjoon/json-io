package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_prettyPrint_Test {

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSuccessivePrettyPrintValues() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(true, false), org.junit.jupiter.params.provider.Arguments.of(false, true));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideIdempotentValues() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(true), org.junit.jupiter.params.provider.Arguments.of(false));
    }

    /**
     * The {@link WriteOptionsBuilder.DefaultWriteOptions} defines many defaults.
     * This helper asserts a few of the most visible ones to guarantee that the
     * {@code prettyPrint} setter does not accidentally modify unrelated state.
     *
     * @param opts the built {@link WriteOptions}
     */
    private void assertDefaultOptionsUnchanged(WriteOptions opts) {
        // short meta‑keys are false by default
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).isShortMetaKeys(), "shortMetaKeys should remain false (default)");
        // writeLongsAsStrings is false by default
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).isWriteLongsAsStrings(), "writeLongsAsStrings should remain false (default)");
        // skipNullFields is false by default
        assertFalse(((WriteOptionsBuilder.DefaultWriteOptions) opts).isSkipNullFields(), "skipNullFields should remain false (default)");
    }

    @Test
    void prettyPrintTrue_setsOption() {
        WriteOptions opts = new WriteOptionsBuilder().prettyPrint(true).build();
        assertTrue(opts.isPrettyPrint(), "prettyPrint(true) should enable pretty printing");
        assertDefaultOptionsUnchanged(opts);
    }

    @Test
    void prettyPrintFalse_setsOption() {
        WriteOptions opts = new WriteOptionsBuilder().prettyPrint(false).build();
        assertFalse(opts.isPrettyPrint(), "prettyPrint(false) should disable pretty printing");
        assertDefaultOptionsUnchanged(opts);
    }

    @Test
    void prettyPrint_returnsSameBuilder_forFluentInterface() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.prettyPrint(true);
        assertSame(builder, returned, "prettyPrint should return the same builder instance for fluent chaining");
    }

    @ParameterizedTest(name = "[{index}] first={0}, second={1}")
    @MethodSource("provideSuccessivePrettyPrintValues")
    void successivePrettyPrintCalls_overwritePreviousValue(boolean first, boolean second) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // first call
        WriteOptionsBuilder afterFirst = builder.prettyPrint(first);
        assertSame(builder, afterFirst, "First call must return the original builder");
        // second call
        WriteOptionsBuilder afterSecond = builder.prettyPrint(second);
        assertSame(builder, afterSecond, "Second call must also return the original builder");
        // final built options must reflect the *second* value
        WriteOptions opts = builder.build();
        assertEquals(second, opts.isPrettyPrint(), "The final prettyPrint flag should match the last call's argument");
        assertDefaultOptionsUnchanged(opts);
    }

    @ParameterizedTest(name = "[{index}] value={0}")
    @MethodSource("provideIdempotentValues")
    void prettyPrintIdempotent_callsReturnSameBuilderAndPreserveValue(boolean value) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // first invocation
        WriteOptionsBuilder firstCall = builder.prettyPrint(value);
        assertSame(builder, firstCall, "First invocation must return the original builder");
        // second (identical) invocation
        WriteOptionsBuilder secondCall = builder.prettyPrint(value);
        assertSame(builder, secondCall, "Second invocation must also return the original builder");
        // final built options must reflect the supplied value
        WriteOptions opts = builder.build();
        assertEquals(value, opts.isPrettyPrint(), "After two identical calls, the prettyPrint flag should remain the supplied value");
        assertDefaultOptionsUnchanged(opts);
    }
}
