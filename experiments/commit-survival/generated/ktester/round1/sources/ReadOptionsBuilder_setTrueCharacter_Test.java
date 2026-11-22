package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.CommonValues;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_setTrueCharacter_Test {

    /* --------------------------------------------------------------------- */
    private static final class TrueCharTestCase {

        final Character input;

        final Character expectedTrue;

        // may be null → use default
        final Character expectedFalse;

        // optional extra builder calls
        final Runnable afterBuilderAction;

        final String description;

        TrueCharTestCase(Character input, Character expectedTrue, Character expectedFalse, Runnable afterBuilderAction, String description) {
            this.input = input;
            this.expectedTrue = expectedTrue;
            this.expectedFalse = expectedFalse;
            this.afterBuilderAction = afterBuilderAction;
            this.description = description;
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> trueCharProvider() {
        return Stream.of(// 1. ordinary non‑null character
        Arguments.of(new TrueCharTestCase('Y', 'Y', null, null, "Non‑null character should be stored and method should return the builder")), // 2. null value
        Arguments.of(new TrueCharTestCase(null, null, null, null, "Null should be accepted and stored as null")), // 3. fluent chaining with setFalseCharacter
        Arguments.of(new TrueCharTestCase('T', 'T', CommonValues.CHARACTER_ZERO, () -> {
            /* no extra action – falseChar stays default */
        }, "True char set, false char remains default")), // 4. whitespace character
        Arguments.of(new TrueCharTestCase(' ', ' ', CommonValues.CHARACTER_ZERO, null, "Whitespace should be stored as true character; false remains default")), // 5. Unicode euro sign
        Arguments.of(new TrueCharTestCase('€', '€', CommonValues.CHARACTER_ZERO, null, "Unicode character should be stored correctly")), // 6. newline control character
        Arguments.of(new TrueCharTestCase('\n', '\n', CommonValues.CHARACTER_ZERO, null, "Control character (newline) should be stored correctly")), // 7. library default true character ('1')
        Arguments.of(new TrueCharTestCase('1', '1', CommonValues.CHARACTER_ZERO, null, "Default true character should be stored like any other value")));
    }

    @Test
    void setTrueCharacter_updatesTrueChar() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character expected = 'Y';
        // Act
        builder.setTrueCharacter(expected);
        ReadOptions readOptions = builder.build();
        // The concrete implementation is package‑private, but the test class is in the same
        // package, so we can cast safely.
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        // Assert
        assertEquals(expected, internal.getConverterOptions().trueChar(), "The true character should be stored in the converter options");
    }

    @Test
    void setTrueCharacter_returnsSameBuilder() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Character ch = 'N';
        // Act
        ReadOptionsBuilder returned = builder.setTrueCharacter(ch);
        // Assert
        assertSame(builder, returned, "setTrueCharacter should return the same builder instance for chaining");
    }

    @Test
    void setTrueCharacter_allowsNull() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act
        builder.setTrueCharacter(null);
        ReadOptions readOptions = builder.build();
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        // Assert
        assertNull(internal.getConverterOptions().trueChar(), "Passing null should result in a null true character in the options");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0.description}")
    @MethodSource("trueCharProvider")
    @DisplayName("setTrueCharacter stores the provided character and returns the builder")
    void setTrueCharacter_parameterized(TrueCharTestCase tc) {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act
        ReadOptionsBuilder returned = builder.setTrueCharacter(tc.input);
        // optional extra builder actions (e.g., setFalseCharacter) – not needed for current cases
        if (tc.afterBuilderAction != null) {
            tc.afterBuilderAction.run();
        }
        // Assert – method must return the same builder for fluent usage
        assertSame(builder, returned, "setTrueCharacter should return the same builder instance");
        // Build the final ReadOptions and inspect the internal converter options
        ReadOptions readOptions = builder.build();
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        // trueChar verification
        assertEquals(tc.expectedTrue, internal.getConverterOptions().trueChar(), "trueChar should match the value supplied to setTrueCharacter");
        // falseChar verification – if a specific expectation was supplied, use it,
        // otherwise fall back to the library default.
        Character expectedFalse = tc.expectedFalse != null ? tc.expectedFalse : CommonValues.CHARACTER_ZERO;
        assertEquals(expectedFalse, internal.getConverterOptions().falseChar(), "falseChar should remain at its default unless explicitly changed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Multiple setTrueCharacter calls – later value overwrites earlier one")
    void setTrueCharacter_multipleCalls_lastWriteWins() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act – call twice with different characters
        builder.setTrueCharacter('X');
        // should win
        builder.setTrueCharacter('Z');
        // Build and assert
        ReadOptions readOptions = builder.build();
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        assertEquals('Z', internal.getConverterOptions().trueChar(), "The second call to setTrueCharacter should overwrite the first");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Fluent chaining: setTrueCharacter followed by setFalseCharacter")
    void setTrueCharacter_thenSetFalseCharacter_fluentChaining() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act – chain the calls
        builder.setTrueCharacter('T').setFalseCharacter('F');
        // Build and assert both characters
        ReadOptions readOptions = builder.build();
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        assertEquals('T', internal.getConverterOptions().trueChar(), "trueChar should be the value set by setTrueCharacter");
        assertEquals('F', internal.getConverterOptions().falseChar(), "falseChar should be updated by setFalseCharacter");
    }
}