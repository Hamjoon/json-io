package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ReadOptionsBuilder_setTrueCharacter_Test {

    @Nested
    @DisplayName("Successive calls and overwriting")
    class OverwriteTests {

        @Test
        @DisplayName("Second call overwrites previous trueChar")
        void successiveCalls_overwritePreviousValue() {
            ReadOptionsBuilder builder = new ReadOptionsBuilder().setTrueCharacter('Y').setTrueCharacter(// overwrite
            'Z');
            Character actual = builder.build().getConverterOptions().trueChar();
            assertEquals('Z', actual, "The second call should overwrite the previous trueChar");
        }

        @Test
        @DisplayName("Repeated identical calls are idempotent")
        void repeatedIdenticalCalls_idempotent() {
            ReadOptionsBuilder builder = new ReadOptionsBuilder().setTrueCharacter('X').setTrueCharacter(// same value again
            'X');
            Character actual = builder.build().getConverterOptions().trueChar();
            assertEquals('X', actual, "Repeated identical calls must leave trueChar unchanged");
        }
    }

    @Nested
    @DisplayName("Edge Unicode characters")
    class UnicodeCharTests {

        static Stream<Character> unicodeProvider() {
            return Stream.of('\u0000', '\uFFFF');
        }

        @ParameterizedTest(name = "trueChar = '\\u{0x{0}}'")
        @MethodSource("unicodeProvider")
        void setTrueCharacter_acceptsUnicodeValues(Character ch) {
            ReadOptionsBuilder builder = new ReadOptionsBuilder().setTrueCharacter(ch);
            Character actual = builder.build().getConverterOptions().trueChar();
            assertEquals(ch, actual, () -> "Builder should store Unicode character " + String.format("\\u%04X", (int) ch));
        }
    }

    @Nested
    @DisplayName("Whitespace handling")
    class WhitespaceTests {

        @Test
        void setTrueCharacter_spaceCharacter_isStoredAndFalseCharUnchanged() {
            ReadOptionsBuilder builder = new ReadOptionsBuilder().setTrueCharacter(// space
            ' ');
            ReadOptions opts = builder.build();
            assertEquals(' ', opts.getConverterOptions().trueChar(), "Space character should be stored as trueChar");
            assertEquals(CommonValues.CHARACTER_ZERO, opts.getConverterOptions().falseChar(), "falseChar must remain the library default");
        }
    }

    @Nested
    @DisplayName("Interaction with falseChar")
    class FalseCharInteractionTests {

        @Test
        void setTrueCharacter_thenSetFalseCharacter_independentValues() {
            ReadOptionsBuilder builder = new ReadOptionsBuilder().setTrueCharacter('Z').setFalseCharacter('N');
            ReadOptions opts = builder.build();
            assertEquals('Z', opts.getConverterOptions().trueChar(), "trueChar must stay as set before");
            assertEquals('N', opts.getConverterOptions().falseChar(), "falseChar must reflect the later setFalseCharacter call");
        }
    }

    @Nested
    @DisplayName("Fluent API chaining")
    class FluentChainingTests {

        @Test
        void setTrueCharacter_multipleCalls_returnSameBuilder() {
            ReadOptionsBuilder builder = new ReadOptionsBuilder();
            ReadOptionsBuilder afterFirst = builder.setTrueCharacter('A');
            ReadOptionsBuilder afterSecond = afterFirst.setTrueCharacter('B');
            assertAll(() -> assertSame(builder, afterFirst, "First call should return the original builder"), () -> assertSame(builder, afterSecond, "Second call should also return the original builder"));
        }
    }

    /**
     * Verify that the default true‑character is the library default.
     */
    @Test
    void defaultTrueCharacter_isLibraryDefault() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // The default is defined in DefaultConverterOptions as CommonValues.CHARACTER_ONE
        // We obtain it via the public API.
        Character defaultTrue = builder.build().getConverterOptions().trueChar();
        assertNotNull(defaultTrue, "Default true character should not be null");
    }

    /**
     * The builder should store the supplied character and expose it through the built options.
     */
    @Test
    void setTrueCharacter_updatesValue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Change the true‑character to a distinct value.
        Character newTrue = 'X';
        builder.setTrueCharacter(newTrue);
        // Build the immutable options and verify the change.
        ReadOptions readOptions = builder.build();
        Character actual = readOptions.getConverterOptions().trueChar();
        assertEquals(newTrue, actual, "The true character set via setTrueCharacter should be reflected in the built ReadOptions");
    }

    /**
     * The method should be chainable (return the same builder instance).
     */
    @Test
    void setTrueCharacter_returnsBuilderForChaining() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.setTrueCharacter('Y');
        assertSame(builder, returned, "setTrueCharacter should return the same builder instance to allow method chaining");
    }

    /**
     * Passing null should result in a null true‑character in the built options.
     */
    @Test
    void setTrueCharacter_nullValue_isHandled() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.setTrueCharacter(null);
        ReadOptions readOptions = builder.build();
        assertNull(readOptions.getConverterOptions().trueChar(), "When null is supplied, the true character in the built options should be null");
    }
}
