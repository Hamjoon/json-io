package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

class ReadOptionsBuilder_closeStream_Test {

    /**
     * Provides a sequence of closeStream calls together with the expected final
     * flag value after {@code build()}.
     *
     * The first argument is a {@link List} of booleans representing successive
     * invocations of {@code closeStream(...)}. The second argument is the
     * expected value of {@link ReadOptions#isCloseStream()} after the last call.
     */
    private static Stream<Arguments> provideCloseStreamSequences() {
        return Stream.of(// No calls – default should be true
        Arguments.of(Collections.emptyList(), true, "default value without any call"), // Single calls
        Arguments.of(List.of(true), true, "single true"), Arguments.of(List.of(false), false, "single false"), // Sequential calls – later overrides earlier
        Arguments.of(List.of(true, false), false, "true then false"), Arguments.of(List.of(false, true), true, "false then true"), // Repeated same value – should stay unchanged
        Arguments.of(List.of(true, true), true, "true then true"), Arguments.of(List.of(false, false), false, "false then false"));
    }

    @Test
    void closeStream_true_returnsBuilderAndSetsOption() {
        // given
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // when
        ReadOptionsBuilder returned = builder.closeStream(true);
        ReadOptions built = returned.build();
        // then
        assertSame(builder, returned, "closeStream should return the same builder instance");
        assertTrue(built.isCloseStream(), "The built ReadOptions should report closeStream = true");
    }

    @Test
    void closeStream_false_returnsBuilderAndSetsOption() {
        // given
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // when
        ReadOptionsBuilder returned = builder.closeStream(false);
        ReadOptions built = returned.build();
        // then
        assertSame(builder, returned, "closeStream should return the same builder instance");
        assertFalse(built.isCloseStream(), "The built ReadOptions should report closeStream = false");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideCloseStreamSequences")
    void closeStream_sequentialCalls_behaviour(List<Boolean> calls, boolean expected, String description) {
        // given
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // when – invoke closeStream for each value in the list, asserting fluent return each time
        for (Boolean flag : calls) {
            ReadOptionsBuilder returned = builder.closeStream(flag);
            assertSame(builder, returned, "closeStream should return the same builder instance for fluent usage");
        }
        // then – the built options must reflect the last supplied flag (or default if none)
        ReadOptions built = builder.build();
        assertEquals(expected, built.isCloseStream(), "After calls " + calls + " the closeStream flag should be " + expected);
    }

    @Test
    void closeStream_doesNotAffectUnrelatedOptions() {
        // given: a fresh builder with default options (failOnUnknownType = true)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // when: we change the closeStream flag
        builder.closeStream(false);
        ReadOptions built = builder.build();
        // then: the unrelated option must retain its default value
        assertTrue(built.isFailOnUnknownType(), "Modifying closeStream must not change failOnUnknownType (should stay true)");
    }
}
