package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.CommonValues;

class ReadOptionsBuilder_setFalseCharacter_Test {

    /**
     * Provides test data for {@link #setFalseCharacter_variousInputs(Character, Character)}.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>the character supplied to {@code setFalseCharacter}</li>
     *   <li>the expected value returned by {@code falseChar()}</li>
     * </ul>
     */
    private static Stream<Arguments> falseCharacterProvider() {
        return Stream.of(// non‑default ordinary character
        Arguments.of('F', 'F'), // library default character (character zero)
        Arguments.of(CommonValues.CHARACTER_ZERO, CommonValues.CHARACTER_ZERO), // explicit null
        Arguments.of(null, null), // another ordinary character
        Arguments.of('X', 'X'), // second call overrides the first (handled in a dedicated test)
        // Unicode snowman
        Arguments.of('\u2603', '\u2603'), // space character
        Arguments.of(' ', ' '));
    }

    @Test
    void setFalseCharacter_changesValue() {
        // Arrange – builder with a custom false character
        ReadOptionsBuilder builder = new ReadOptionsBuilder().setFalseCharacter('N');
        // Act – build the options
        ReadOptions options = builder.build();
        // Assert – the false character is the one we set
        assertEquals('N', options.getConverterOptions().falseChar(), "False character should be set to the supplied value");
    }

    @Test
    void setFalseCharacter_returnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.setFalseCharacter('Z');
        // The method should return the same builder to allow chaining
        assertSame(builder, returned, "setFalseCharacter should return the same builder instance for fluent usage");
    }

    @Test
    void setFalseCharacter_nullResetsToNull() {
        // Arrange – explicitly set the false character to null
        ReadOptionsBuilder builder = new ReadOptionsBuilder().setFalseCharacter(null);
        // Act
        ReadOptions options = builder.build();
        // Assert – the false character is now null (the builder does not guard against null)
        assertNull(options.getConverterOptions().falseChar(), "False character should be null when setFalseCharacter(null) is called");
    }

    @Test
    void falseCharacterDefaultsToZeroWhenNotSet() {
        // Arrange – builder without calling setFalseCharacter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act
        ReadOptions options = builder.build();
        // Assert – default false character is the library's default (character zero)
        // The default is defined in DefaultConverterOptions as CommonValues.CHARACTER_ZERO.
        // We verify that it is not null and equals the expected default value.
        Character defaultFalse = options.getConverterOptions().falseChar();
        assertNotNull(defaultFalse, "Default false character should not be null");
        assertEquals('0', defaultFalse, "Default false character should be the character zero ('0')");
    }

    /**
     * Parameterised test covering a variety of valid inputs, including null,
     * Unicode, whitespace and the library defaults.
     */
    @ParameterizedTest(name = "{index}: setFalseCharacter({0}) → expected ''{1}''")
    @MethodSource("falseCharacterProvider")
    void setFalseCharacter_variousInputs(Character input, Character expected) {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder().setFalseCharacter(input);
        // Act
        ReadOptions options = builder.build();
        // Assert
        assertEquals(expected, options.getConverterOptions().falseChar(), () -> "False character should be " + (expected == null ? "null" : "'" + expected + "'"));
    }

    /**
     * Verify that a second call to {@code setFalseCharacter} overrides the previous value.
     */
    @Test
    void setFalseCharacter_multipleCalls_lastOneWins() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().setFalseCharacter('A').setFalseCharacter(// override
        'B');
        ReadOptions options = builder.build();
        assertEquals('B', options.getConverterOptions().falseChar(), "The last call to setFalseCharacter should determine the stored value");
    }

    /**
     * Ensure that setting the false character does not affect the true character,
     * which should remain at its default value.
     */
    @Test
    void setFalseCharacter_doesNotChangeTrueCharacter() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().setFalseCharacter('Z');
        ReadOptions options = builder.build();
        assertEquals(CommonValues.CHARACTER_ONE, options.getConverterOptions().trueChar(), "True character should stay at the default (CommonValues.CHARACTER_ONE)");
        assertEquals('Z', options.getConverterOptions().falseChar(), "False character should be the value we set");
    }

    /**
     * Verify that after setting {@code null}, a subsequent non‑null value replaces it.
     */
    @Test
    void setFalseCharacter_nullThenNonNull_overwritesPrevious() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().setFalseCharacter(// first set to null
        null).setFalseCharacter(// then overwrite
        '1');
        ReadOptions options = builder.build();
        assertEquals('1', options.getConverterOptions().falseChar(), "A later non‑null value should overwrite a previously set null");
    }
}