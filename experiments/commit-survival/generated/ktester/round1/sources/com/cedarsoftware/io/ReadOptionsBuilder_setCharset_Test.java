package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Locale;
import java.util.stream.Stream;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;

class ReadOptionsBuilder_setCharset_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid cross‑test contamination.
        builder = new ReadOptionsBuilder();
    }

    private static Stream<Arguments> basicCharsetProvider() {
        return Stream.of(Arguments.of(StandardCharsets.UTF_8, "default UTF‑8 charset"), Arguments.of(StandardCharsets.ISO_8859_1, "non‑default ISO‑8859‑1 charset"), Arguments.of(null, "null charset should be accepted"));
    }

    @Test
    void setCharset_updatesConverterOptions() {
        // GIVEN
        Charset expected = StandardCharsets.ISO_8859_1;
        // WHEN
        builder.setCharset(expected);
        ReadOptions built = builder.build();
        // THEN
        assertNotNull(built, "Built ReadOptions should not be null");
        // The ReadOptions interface exposes the converter options via getConverterOptions()
        Charset actual = built.getConverterOptions().getCharset();
        assertEquals(expected, actual, "Charset set via builder should be reflected in built options");
    }

    @Test
    void setCharset_returnsSameBuilderInstance() {
        // GIVEN
        Charset charset = StandardCharsets.US_ASCII;
        // WHEN
        ReadOptionsBuilder returned = builder.setCharset(charset);
        // THEN
        assertSame(builder, returned, "setCharset should return the same builder instance for chaining");
    }

    @Test
    void setCharset_allowsNullValue() {
        // GIVEN
        Charset nullCharset = null;
        // WHEN
        builder.setCharset(nullCharset);
        ReadOptions built = builder.build();
        // THEN
        assertNull(built.getConverterOptions().getCharset(), "When null charset is supplied, the built options should contain a null charset");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests – basic functionality
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] charset={0}")
    @MethodSource("basicCharsetProvider")
    void setCharset_basicFunctionality(Charset charset, String description) {
        // GIVEN – charset supplied by the test data
        // WHEN
        ReadOptionsBuilder returned = builder.setCharset(charset);
        ReadOptions built = builder.build();
        // THEN
        assertSame(builder, returned, "setCharset must return the same builder instance for chaining");
        assertNotNull(built, "Built ReadOptions should not be null");
        assertEquals(charset, built.getConverterOptions().getCharset(), "Charset stored in built options does not match the supplied value");
    }

    /* -------------------------------------------------------------
     *  Interaction with other setters
     * ------------------------------------------------------------- */
    @Test
    void setCharset_doesNotAffectOtherOptions() {
        // GIVEN
        Charset charset = StandardCharsets.UTF_16;
        Locale locale = Locale.GERMANY;
        // WHEN
        builder.setCharset(charset).setLocale(locale);
        ReadOptions built = builder.build();
        // THEN
        assertEquals(charset, built.getConverterOptions().getCharset(), "Charset should be the one set via setCharset");
        assertEquals(locale, built.getConverterOptions().getLocale(), "Locale should be the one set via setLocale");
    }

    /* -------------------------------------------------------------
     *  Multiple updates – last call wins
     * ------------------------------------------------------------- */
    @Test
    void setCharset_multipleUpdates_lastOneWins() {
        // GIVEN
        builder.setCharset(StandardCharsets.UTF_8).setCharset(StandardCharsets.ISO_8859_1).// last update
        setCharset(StandardCharsets.UTF_16);
        // WHEN
        ReadOptions built = builder.build();
        // THEN
        assertEquals(StandardCharsets.UTF_16, built.getConverterOptions().getCharset(), "The charset from the last setCharset invocation must be stored");
    }

    /* -------------------------------------------------------------
     *  NPE when the internal DefaultReadOptions instance is null
     * ------------------------------------------------------------- */
    @Test
    void setCharset_throwsNPE_whenOptionsFieldIsNull() throws Exception {
        // GIVEN – use reflection to null‑out the private final field 'options'
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.setCharset(StandardCharsets.UTF_8), "Calling setCharset with a null internal options field should throw NPE");
    }

    /* -------------------------------------------------------------
     *  NPE when the nested ConverterOptions instance is null
     * ------------------------------------------------------------- */
    @Test
    void setCharset_throwsNPE_whenConverterOptionsIsNull() throws Exception {
        // GIVEN – obtain the DefaultReadOptions instance and null‑out its 'converterOptions' field
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultReadOptions = optionsField.get(builder);
        Field converterOptionsField = defaultReadOptions.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        converterOptionsField.set(defaultReadOptions, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.setCharset(StandardCharsets.ISO_8859_1), "Calling setCharset when converterOptions is null should throw NPE");
    }

    /* -------------------------------------------------------------
     *  Accept custom Charset implementation without exception
     * ------------------------------------------------------------- */
    @Test
    void setCharset_acceptsCustomCharsetImplementation() {
        // GIVEN – an anonymous subclass of Charset (minimal implementation)
        Charset custom = new Charset("X-CUSTOM", new String[0]) {

            @Override
            public boolean contains(Charset cs) {
                return false;
            }

            @Override
            public CharsetDecoder newDecoder() {
                // not used in this test
                return null;
            }

            @Override
            public CharsetEncoder newEncoder() {
                // not used in this test
                return null;
            }
        };
        // WHEN
        builder.setCharset(custom);
        ReadOptions built = builder.build();
        // THEN
        assertSame(custom, built.getConverterOptions().getCharset(), "Custom Charset instance should be stored unchanged");
    }
}
