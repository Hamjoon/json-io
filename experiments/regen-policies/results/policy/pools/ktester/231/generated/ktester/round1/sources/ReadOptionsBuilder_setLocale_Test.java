package com.cedarsoftware.io;

import java.util.Locale;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_setLocale_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern consistent.
        builder = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// Standard non‑null locale (US)
        Arguments.of(Locale.US, true, Locale.US), // Null locale
        Arguments.of(null, true, null), // Custom locale (French Canada)
        Arguments.of(new Locale("fr", "CA"), true, new Locale("fr", "CA")));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// ROOT locale
        Arguments.of(Locale.ROOT, Locale.ROOT), // British English via language tag
        Arguments.of(Locale.forLanguageTag("en-GB"), Locale.forLanguageTag("en-GB")), // Overwrite test: set US then CANADA_FRENCH, expecting the second
        Arguments.of(Locale.CANADA_FRENCH, Locale.CANADA_FRENCH), // Complex locale with script (Traditional Chinese for Taiwan)
        Arguments.of(Locale.forLanguageTag("zh-Hant-TW"), Locale.forLanguageTag("zh-Hant-TW")));
    }

    @Test
    void setLocale_changesLocaleInBuiltOptions() {
        // GIVEN
        Locale expected = Locale.FRANCE;
        // WHEN
        ReadOptions options = builder.setLocale(expected).build();
        // THEN
        assertNotNull(options, "Built options should not be null");
        assertEquals(expected, options.getConverterOptions().getLocale(), "Locale set via builder should be reflected in the built ReadOptions");
    }

    @Test
    void setLocale_allowsNullLocale() {
        // GIVEN
        Locale nullLocale = null;
        // WHEN
        ReadOptions options = builder.setLocale(nullLocale).build();
        // THEN
        assertNotNull(options, "Built options should not be null even when locale is null");
        assertNull(options.getConverterOptions().getLocale(), "Locale should be null when explicitly set to null");
    }

    @Test
    void setLocale_isChainable() {
        // GIVEN
        Locale locale = Locale.JAPAN;
        // WHEN
        ReadOptionsBuilder returnedBuilder = builder.setLocale(locale);
        // THEN
        // The method should return the same builder instance to allow method chaining.
        assertSame(builder, returnedBuilder, "setLocale should return the same builder instance for chaining");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests – basic functionality group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setLocale({0}) → builderReturned={1}, localeInBuiltOptions={2}")
    @MethodSource("basicFunctionalityProvider")
    void setLocale_basicFunctionality(Locale inputLocale, boolean builderReturned, Locale expectedLocale) {
        // WHEN
        ReadOptionsBuilder returned = builder.setLocale(inputLocale);
        ReadOptions options = builder.build();
        // THEN
        if (builderReturned) {
            assertSame(builder, returned, "Builder should be returned for chaining");
        } else {
            assertNotSame(builder, returned, "Builder should not be returned (unexpected)");
        }
        assertEquals(expectedLocale, options.getConverterOptions().getLocale(), "Locale stored in built options does not match expectation");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests – edge cases and multiple invocations
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setLocale edge case: {0}")
    @MethodSource("edgeCasesProvider")
    void setLocale_edgeCases(Locale inputLocale, Locale expectedLocale) {
        // WHEN
        builder.setLocale(inputLocale);
        ReadOptions options = builder.build();
        // THEN
        assertEquals(expectedLocale, options.getConverterOptions().getLocale(), "Edge case locale should be stored correctly");
    }

    @Test
    void setLocale_overwritesPreviousLocale() {
        // GIVEN
        builder.setLocale(Locale.US);
        // WHEN – second call overwrites the first
        builder.setLocale(Locale.CANADA_FRENCH);
        ReadOptions options = builder.build();
        // THEN
        assertEquals(Locale.CANADA_FRENCH, options.getConverterOptions().getLocale(), "Second setLocale call should overwrite the first");
    }

    @Test
    void setLocale_multipleBuildsFromSameBuilderCaptureRespectiveLocales() {
        // First build with Japan locale
        builder.setLocale(Locale.JAPAN);
        ReadOptions firstOptions = builder.build();
        assertEquals(Locale.JAPAN, firstOptions.getConverterOptions().getLocale(), "First built options should contain the locale set before the first build");
        // Change locale to Italy and build again
        builder.setLocale(Locale.ITALY);
        ReadOptions secondOptions = builder.build();
        assertEquals(Locale.ITALY, secondOptions.getConverterOptions().getLocale(), "Second built options should reflect the new locale after it was changed");
    }
}
