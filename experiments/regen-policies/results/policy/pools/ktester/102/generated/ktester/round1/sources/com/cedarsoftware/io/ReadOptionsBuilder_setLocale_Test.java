package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Locale;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class ReadOptionsBuilder_setLocale_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test.
        builder = new ReadOptionsBuilder();
    }

    /**
     * Parameter source for valid locale values.
     */
    private static Stream<Arguments> validLocaleProvider() {
        return Stream.of(// US locale (language only + country)
        Arguments.of(Locale.US, "en", "US", ""), // France locale (language + country)
        Arguments.of(Locale.FRANCE, "fr", "FR", ""), // Language‑only locale
        Arguments.of(new Locale("en"), "en", "", ""), // Language + country
        Arguments.of(new Locale("de", "DE"), "de", "DE", ""), // Language + country + variant
        Arguments.of(new Locale("ja", "JP", "JP"), "ja", "JP", "JP"), // Canada locale (used for fluent‑interface test)
        Arguments.of(Locale.CANADA, "en", "CA", ""));
    }

    @Test
    void setLocale_ShouldUpdateConverterOptionsLocale() {
        // GIVEN
        Locale expectedLocale = Locale.FRANCE;
        // WHEN
        builder.setLocale(expectedLocale);
        ReadOptions readOptions = builder.build();
        // THEN
        assertNotNull(readOptions, "build() should return a non‑null ReadOptions instance");
        assertEquals(expectedLocale, readOptions.getConverterOptions().getLocale(), "The locale set via setLocale should be reflected in the built ReadOptions");
    }

    /**
     * Verifies that {@code setLocale} stores the supplied locale and returns the same builder instance.
     */
    @ParameterizedTest(name = "[{index}] setLocale({0}) should store locale")
    @MethodSource("validLocaleProvider")
    void setLocale_ShouldStoreLocaleAndReturnThis(Locale inputLocale, String expectedLanguage, String expectedCountry, String expectedVariant) {
        // WHEN: invoke the method
        ReadOptionsBuilder returned = builder.setLocale(inputLocale);
        // THEN: fluent interface – the same instance must be returned
        assertSame(builder, returned, "setLocale must return the same builder instance for method chaining");
        // AND: the built ReadOptions must contain the exact locale we set
        ReadOptions readOptions = builder.build();
        assertNotNull(readOptions, "build() should not return null");
        Locale actual = readOptions.getConverterOptions().getLocale();
        assertEquals(inputLocale, actual, "The locale retrieved from ReadOptions must equal the one supplied to setLocale");
        // Additional sanity checks for language/country/variant components
        assertEquals(expectedLanguage, actual.getLanguage(), "Locale language component mismatch");
        assertEquals(expectedCountry, actual.getCountry(), "Locale country component mismatch");
        assertEquals(expectedVariant, actual.getVariant(), "Locale variant component mismatch");
    }

    /**
     * Verifies that passing {@code null} is accepted and stored as {@code null}.
     */
    @Test
    void setLocale_WithNull_ShouldStoreNullAndReturnThis() {
        // WHEN
        ReadOptionsBuilder returned = builder.setLocale(null);
        // THEN: fluent interface
        assertSame(builder, returned, "setLocale(null) must return the same builder instance");
        // AND: locale should be null in the built options
        ReadOptions readOptions = builder.build();
        assertNotNull(readOptions, "build() should not return null");
        assertNull(readOptions.getConverterOptions().getLocale(), "Locale should be null after calling setLocale(null)");
    }

    /**
     * Verifies that a second call to {@code setLocale} overwrites the previous value.
     */
    @Test
    void setLocale_Twice_ShouldOverridePreviousLocale() {
        // First call
        builder.setLocale(Locale.US);
        // Second call with a different locale
        ReadOptionsBuilder returned = builder.setLocale(Locale.FRANCE);
        // Fluent interface check
        assertSame(builder, returned, "Second setLocale call must still return the same builder instance");
        // Verify final locale is the last one supplied
        ReadOptions readOptions = builder.build();
        assertNotNull(readOptions, "build() should not return null");
        assertEquals(Locale.FRANCE, readOptions.getConverterOptions().getLocale(), "The locale should reflect the last setLocale invocation (Locale.FRANCE)");
    }

    /**
     * Explicit test for the fluent‑interface contract (already covered in parameterized tests,
     * but kept as a dedicated, self‑documenting test).
     */
    @Test
    void setLocale_FluentInterfaceConsistency() {
        // GIVEN
        Locale locale = Locale.CANADA;
        // WHEN
        ReadOptionsBuilder returned = builder.setLocale(locale);
        // THEN
        assertSame(builder, returned, "setLocale must return 'this' to allow method chaining");
    }
}
