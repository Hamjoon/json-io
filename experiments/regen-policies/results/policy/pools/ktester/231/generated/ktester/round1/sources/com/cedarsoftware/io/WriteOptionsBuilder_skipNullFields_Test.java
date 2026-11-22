package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_skipNullFields_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure builder reference is cleared between tests
        builder = null;
    }

    private static Stream<Arguments> provideToggleScenarios() {
        return Stream.of(// true -> false => false
        Arguments.of(true, false, false), // false -> true => true
        Arguments.of(false, true, true));
    }

    private static Stream<Arguments> provideIdempotentScenarios() {
        return Stream.of(Arguments.of(true, 2), Arguments.of(false, 2));
    }

    private static Stream<Arguments> provideInteractionScenarios() {
        return Stream.of(// prettyPrint first, then skipNullFields
        Arguments.of(true, true), // skipNullFields first, then prettyPrint false
        Arguments.of(false, true));
    }

    @Test
    void skipNullFields_true_isReflectedInBuiltOptions() {
        // given: a fresh builder
        // when: skipNullFields(true) is called and the options are built
        WriteOptions opts = builder.skipNullFields(true).build();
        // then: the resulting WriteOptions reports skipNullFields == true
        assertTrue(opts.isSkipNullFields(), "skipNullFields should be true after calling skipNullFields(true)");
    }

    @Test
    void skipNullFields_false_isReflectedInBuiltOptions() {
        // given: a fresh builder
        // when: skipNullFields(false) is called and the options are built
        WriteOptions opts = builder.skipNullFields(false).build();
        // then: the resulting WriteOptions reports skipNullFields == false
        assertFalse(opts.isSkipNullFields(), "skipNullFields should be false after calling skipNullFields(false)");
    }

    @Test
    void skipNullFields_default_isFalse() {
        // given: a fresh builder with no explicit call to skipNullFields
        // when: the options are built
        WriteOptions opts = builder.build();
        // then: the default value is false
        assertFalse(opts.isSkipNullFields(), "skipNullFields should be false by default");
    }

    @Test
    void skipNullFields_returnsBuilder_forFluentChaining() {
        // given: a fresh builder
        // when: skipNullFields is called
        WriteOptionsBuilder returned = builder.skipNullFields(true);
        // then: the same instance is returned to allow method chaining
        assertSame(builder, returned, "skipNullFields should return the same builder instance for fluent API");
    }

    @Test
    void skipNullFields_doesNotAffectOtherOptions() {
        // given: a builder where another option is set (prettyPrint)
        WriteOptionsBuilder b = new WriteOptionsBuilder().prettyPrint(true).skipNullFields(true);
        // when: the options are built
        WriteOptions opts = b.build();
        // then: both options are correctly reflected
        assertTrue(opts.isPrettyPrint(), "prettyPrint should remain true");
        assertTrue(opts.isSkipNullFields(), "skipNullFields should be true");
    }

    /**
     * Basic behavior: setting true then false (or vice‑versa) should reflect the
     * last call made before {@code build()}.
     */
    @ParameterizedTest(name = "{index} => first={0}, second={1}, expected={2}")
    @MethodSource("provideToggleScenarios")
    void skipNullFields_successiveCallsToggle(boolean first, boolean second, boolean expected) {
        // Apply first setting
        builder.skipNullFields(first);
        // Apply second setting (overwrites the first)
        builder.skipNullFields(second);
        WriteOptions opts = builder.build();
        assertEquals(expected, opts.isSkipNullFields(), () -> String.format("After successive calls skipNullFields(%s) then skipNullFields(%s) " + "expected isSkipNullFields() == %s", first, second, expected));
    }

    /**
     * Idempotent setting: calling the same value multiple times must leave the flag
     * unchanged.
     */
    @ParameterizedTest(name = "{index} => value={0}, repetitions={1}")
    @MethodSource("provideIdempotentScenarios")
    void skipNullFields_idempotentSetting(boolean value, int repetitions) {
        for (int i = 0; i < repetitions; i++) {
            builder.skipNullFields(value);
        }
        WriteOptions opts = builder.build();
        assertEquals(value, opts.isSkipNullFields(), () -> String.format("Calling skipNullFields(%s) %d times should result in isSkipNullFields() == %s", value, repetitions, value));
    }

    /**
     * Verify that the builder remains mutable after a {@code build()} call.
     * The first built options reflect the state at that moment, while a later
     * {@code build()} reflects any subsequent modifications.
     */
    @Test
    void skipNullFields_mutationAfterBuild() {
        // First configuration: false
        builder.skipNullFields(false);
        WriteOptions firstOpts = builder.build();
        assertFalse(firstOpts.isSkipNullFields(), "First built options should have skipNullFields == false");
        // Mutate builder: set to true
        builder.skipNullFields(true);
        WriteOptions secondOpts = builder.build();
        assertTrue(secondOpts.isSkipNullFields(), "Second built options should have skipNullFields == true after mutation");
    }

    /**
     * Interaction with another option set before or after {@code skipNullFields}.
     * Ensures that setting one flag does not unintentionally reset the other.
     */
    @ParameterizedTest(name = "{index} => prettyFirst={0}, skipFirst={1}")
    @MethodSource("provideInteractionScenarios")
    void skipNullFields_interactionWithOtherOptions(boolean prettyFirst, boolean skipFirst) {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        if (prettyFirst) {
            b.prettyPrint(true);
        }
        b.skipNullFields(skipFirst);
        if (!prettyFirst) {
            // set prettyPrint after skipNullFields
            b.prettyPrint(false);
        }
        WriteOptions opts = b.build();
        assertEquals(skipFirst, opts.isSkipNullFields(), "skipNullFields flag should match the value set");
        assertEquals(prettyFirst ? true : false, opts.isPrettyPrint(), "prettyPrint flag should retain the value set independently");
    }
}