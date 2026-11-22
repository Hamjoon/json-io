package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_writeLongsAsStrings_Test {

    /**
     * Provides sequential calls (true→false and false→true) together with the
     * expected final flag value.
     */
    static Stream<Arguments> sequentialCallsProvider() {
        @SuppressWarnings("unchecked")
        Consumer<WriteOptionsBuilder>[] first = new Consumer[] { (Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(true), (Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(false) };
        @SuppressWarnings("unchecked")
        Consumer<WriteOptionsBuilder>[] second = new Consumer[] { (Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(false), (Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(true) };
        return Stream.of(Arguments.of(first, false), Arguments.of(second, true));
    }

    /**
     * Provides idempotent true‑setting calls.
     */
    static Stream<Arguments> idempotentTrueProvider() {
        @SuppressWarnings("unchecked")
        Consumer<WriteOptionsBuilder>[] actions = new Consumer[] { (Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(true), (Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(true) };
        return Stream.of(Arguments.of(actions, true));
    }

    /**
     * Provides idempotent false‑setting calls.
     */
    static Stream<Arguments> idempotentFalseProvider() {
        @SuppressWarnings("unchecked")
        Consumer<WriteOptionsBuilder>[] actions = new Consumer[] { (Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(false), (Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(false) };
        return Stream.of(Arguments.of(actions, false));
    }

    /**
     * Provides a single‑action test (true or false) together with the expected
     * flag value after {@code build()}.
     */
    static Stream<Arguments> singleActionProvider() {
        return Stream.of(Arguments.of((Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(true), true), Arguments.of((Consumer<WriteOptionsBuilder>) b -> b.writeLongsAsStrings(false), false));
    }

    @Test
    void defaultWriteLongsAsStringsIsFalse() {
        WriteOptions opts = new WriteOptionsBuilder().build();
        assertFalse(opts.isWriteLongsAsStrings(), "By default, writeLongsAsStrings should be false");
    }

    @Test
    void writeLongsAsStringsTrueSetsOption() {
        WriteOptions opts = new WriteOptionsBuilder().writeLongsAsStrings(true).build();
        assertTrue(opts.isWriteLongsAsStrings(), "writeLongsAsStrings(true) should enable the option");
    }

    @Test
    void writeLongsAsStringsFalseDisablesOption() {
        // First enable it, then disable to ensure the setter really changes the state
        WriteOptions opts = new WriteOptionsBuilder().writeLongsAsStrings(true).writeLongsAsStrings(false).build();
        assertFalse(opts.isWriteLongsAsStrings(), "writeLongsAsStrings(false) should disable the option");
    }

    @Test
    void methodReturnsBuilderForChaining() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.writeLongsAsStrings(true);
        assertSame(builder, returned, "writeLongsAsStrings should return the same builder instance for method chaining");
    }

    @ParameterizedTest(name = "Sequential calls → expected writeLongsAsStrings={1}")
    @MethodSource("sequentialCallsProvider")
    void testMultipleSequentialCalls(Consumer<WriteOptionsBuilder>[] actions, boolean expected) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        for (Consumer<WriteOptionsBuilder> action : actions) {
            action.accept(builder);
        }
        WriteOptions opts = builder.build();
        assertEquals(expected, opts.isWriteLongsAsStrings(), "Final flag after sequential calls should match expected");
    }

    @ParameterizedTest(name = "Idempotent true calls → expected writeLongsAsStrings={1}")
    @MethodSource("idempotentTrueProvider")
    void testIdempotentTrueSetting(Consumer<WriteOptionsBuilder>[] actions, boolean expected) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        for (Consumer<WriteOptionsBuilder> action : actions) {
            action.accept(builder);
        }
        WriteOptions opts = builder.build();
        assertEquals(expected, opts.isWriteLongsAsStrings(), "Calling writeLongsAsStrings(true) repeatedly should leave the flag true");
    }

    @ParameterizedTest(name = "Idempotent false calls → expected writeLongsAsStrings={1}")
    @MethodSource("idempotentFalseProvider")
    void testIdempotentFalseSetting(Consumer<WriteOptionsBuilder>[] actions, boolean expected) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        for (Consumer<WriteOptionsBuilder> action : actions) {
            action.accept(builder);
        }
        WriteOptions opts = builder.build();
        assertEquals(expected, opts.isWriteLongsAsStrings(), "Calling writeLongsAsStrings(false) repeatedly should keep the flag false");
    }

    @ParameterizedTest(name = "Single action → expected writeLongsAsStrings={1}")
    @MethodSource("singleActionProvider")
    void testBuildReflectsFlagAfterSetting(Consumer<WriteOptionsBuilder> action, boolean expected) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        action.accept(builder);
        WriteOptions opts = builder.build();
        assertEquals(expected, opts.isWriteLongsAsStrings(), "build() must reflect the flag value set by writeLongsAsStrings");
    }

    @Test
    void testFluentChainWithAnotherBuilderMethod() {
        WriteOptions opts = new WriteOptionsBuilder().writeLongsAsStrings(// first flag
        true).prettyPrint(// another builder option
        true).build();
        assertAll("fluent chain verification", () -> assertTrue(opts.isWriteLongsAsStrings(), "writeLongsAsStrings(true) should be reflected"), () -> assertTrue(opts.isPrettyPrint(), "prettyPrint(true) should be reflected"));
    }

    @Test
    void testBuilderInstanceConsistencyAcrossCalls() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder afterFirst = builder.writeLongsAsStrings(true);
        WriteOptionsBuilder afterSecond = afterFirst.writeLongsAsStrings(false);
        WriteOptionsBuilder afterThird = afterSecond.prettyPrint(true);
        // All returned instances must be the original builder (reference equality)
        assertAll("builder instance consistency", () -> assertSame(builder, afterFirst, "First call should return the same instance"), () -> assertSame(builder, afterSecond, "Second call should return the same instance"), () -> assertSame(builder, afterThird, "Third call should return the same instance"));
    }
}
