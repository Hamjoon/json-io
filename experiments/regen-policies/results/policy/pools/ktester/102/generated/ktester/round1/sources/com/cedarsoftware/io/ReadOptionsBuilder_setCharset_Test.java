package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_setCharset_Test {

    private ReadOptionsBuilder builder;

    /* --------------------------------------------------------------
     * Helper class to pass parameters to the parameterized test.
     * -------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final Charset input;

        final Charset expected;

        final String description;

        ArgumentsHolder(Charset input, Charset expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    /* --------------------------------------------------------------
     * Parameterized tests for the basic setCharset behaviour.
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> charsetProvider() {
        return Stream.of(new ArgumentsHolder(StandardCharsets.UTF_8, StandardCharsets.UTF_8, "Set UTF‑8 charset"), new ArgumentsHolder(StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1, "Set ISO‑8859‑1 charset"), new ArgumentsHolder(null, null, "Set null charset"), new ArgumentsHolder(StandardCharsets.UTF_16, StandardCharsets.UTF_16, "Set UTF‑16 charset"));
    }

    @Test
    void setCharset_ShouldUpdateConverterOptionsCharsetAndReturnBuilder() {
        // GIVEN
        Charset expected = StandardCharsets.ISO_8859_1;
        // WHEN
        ReadOptionsBuilder returned = builder.setCharset(expected);
        ReadOptions builtOptions = builder.build();
        Charset actual = builtOptions.getConverterOptions().getCharset();
        // THEN
        assertSame(builder, returned, "setCharset should return the same builder instance for chaining");
        assertEquals(expected, actual, "The charset set in the builder should be reflected in the built ReadOptions");
    }

    @Test
    void setCharset_WithUtf8_ShouldUpdateCorrectly() {
        // GIVEN
        Charset expected = StandardCharsets.UTF_8;
        // WHEN
        builder.setCharset(expected);
        ReadOptions builtOptions = builder.build();
        Charset actual = builtOptions.getConverterOptions().getCharset();
        // THEN
        assertEquals(expected, actual, "UTF-8 charset should be stored correctly");
    }

    @Test
    void setCharset_WithNull_ShouldAllowNullCharset() {
        // GIVEN
        Charset expected = null;
        // WHEN
        builder.setCharset(expected);
        ReadOptions builtOptions = builder.build();
        Charset actual = builtOptions.getConverterOptions().getCharset();
        // THEN
        assertNull(actual, "Setting a null charset should result in a null charset in the built options");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("charsetProvider")
    void setCharset_ShouldUpdateConverterOptionsAndReturnBuilder(ArgumentsHolder holder) {
        // GIVEN
        Charset input = holder.input;
        Charset expected = holder.expected;
        // WHEN
        ReadOptionsBuilder returned = builder.setCharset(input);
        ReadOptions builtOptions = builder.build();
        Charset actual = builtOptions.getConverterOptions().getCharset();
        // THEN
        assertSame(builder, returned, "setCharset should return the same builder instance for chaining");
        assertEquals(expected, actual, "The charset stored in the built options must match the input");
    }

    /* --------------------------------------------------------------
     * Test that multiple invocations override the previous value.
     * -------------------------------------------------------------- */
    @Test
    void setCharset_MultipleCalls_LastOneWins() {
        // GIVEN
        Charset first = StandardCharsets.US_ASCII;
        Charset second = StandardCharsets.UTF_16BE;
        // WHEN
        builder.setCharset(first);
        builder.setCharset(second);
        ReadOptions builtOptions = builder.build();
        Charset actual = builtOptions.getConverterOptions().getCharset();
        // THEN
        assertEquals(second, actual, "After two calls, the charset should be the one from the second call");
    }

    /* --------------------------------------------------------------
     * Dynamic charset creation via Charset.forName(...)
     * -------------------------------------------------------------- */
    @Test
    void setCharset_DynamicCharset_ShouldStoreEquivalentStandardCharset() {
        // GIVEN
        // runtime created charset
        Charset dynamic = Charset.forName("UTF-8");
        // WHEN
        builder.setCharset(dynamic);
        ReadOptions builtOptions = builder.build();
        Charset actual = builtOptions.getConverterOptions().getCharset();
        // THEN
        assertEquals(StandardCharsets.UTF_8, actual, "Dynamically created charset should be stored correctly");
    }

    /* --------------------------------------------------------------
     * Verify that the builder returns itself (identity) for chaining.
     * -------------------------------------------------------------- */
    @Test
    void setCharset_ReturnsSameBuilderInstance() {
        // GIVEN
        Charset charset = StandardCharsets.UTF_16;
        // WHEN
        ReadOptionsBuilder returned = builder.setCharset(charset);
        // THEN
        assertSame(builder, returned, "setCharset must return the same builder instance to allow fluent API usage");
    }

    /* --------------------------------------------------------------
     * Exception scenario – internal options field set to null via reflection.
     * -------------------------------------------------------------- */
    @Test
    void setCharset_WhenInternalOptionsIsNull_ShouldThrowNullPointerException() throws Exception {
        // GIVEN: corrupt the builder's internal state
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.setCharset(StandardCharsets.UTF_8), "Calling setCharset with a null internal options field should throw NPE");
    }
}
