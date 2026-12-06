package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_setLocale_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering state is kept
        builder = null;
    }

    /**
     * Supplies a range of locales covering normal, custom, root, language‑tag
     * and {@code null} scenarios.
     */
    private static Stream<Arguments> localeProvider() {
        return Stream.of(// standard constant
        Arguments.of(Locale.US, Locale.US), // custom locale created via constructor
        Arguments.of(new Locale("fr", "FR"), new Locale("fr", "FR")), // null locale (edge case)
        Arguments.of(null, null), // ROOT locale – special constant representing the empty locale
        Arguments.of(Locale.ROOT, Locale.ROOT), // Locale from IETF language tag
        Arguments.of(Locale.forLanguageTag("de-DE"), Locale.forLanguageTag("de-DE")));
    }

    @Test
    void setLocale_changesLocaleInBuiltOptions() {
        // GIVEN
        Locale expected = Locale.FRANCE;
        // WHEN
        ReadOptions built = builder.setLocale(expected).build();
        // THEN
        // The built ReadOptions should expose the locale via its ConverterOptions
        Locale actual = built.getConverterOptions().getLocale();
        assertEquals(expected, actual, "The locale set via ReadOptionsBuilder.setLocale should be reflected in the built ReadOptions");
    }

    @Test
    void setLocale_nullResultsInNullLocaleInBuiltOptions() {
        // GIVEN
        Locale expected = null;
        // WHEN
        ReadOptions built = builder.setLocale(expected).build();
        // THEN
        Locale actual = built.getConverterOptions().getLocale();
        assertNull(actual, "Setting a null locale should result in a null locale in the built ReadOptions");
    }

    /**
     * Verifies that {@code setLocale} stores the supplied {@link Locale}
     * (including {@code null}) and that the value can be retrieved from the
     * built {@link ReadOptions}.
     */
    @ParameterizedTest(name = "[{index}] locale = {0}")
    @MethodSource("localeProvider")
    void setLocale_storesProvidedLocale(Locale inputLocale, Locale expectedLocale) {
        // WHEN
        ReadOptions built = builder.setLocale(inputLocale).build();
        // THEN
        Locale actual = built.getConverterOptions().getLocale();
        assertEquals(expectedLocale, actual, () -> "Expected locale to be " + expectedLocale + " but was " + actual);
    }

    /**
     * The builder should return itself to allow method chaining.
     */
    @Test
    void setLocale_returnsSameBuilderInstance() {
        // GIVEN
        ReadOptionsBuilder returned = builder.setLocale(Locale.JAPAN);
        // THEN
        assertSame(builder, returned, "setLocale should return the same builder instance for fluent chaining");
    }

    /**
     * When {@code setLocale} is invoked multiple times, the last invocation
     * wins. This test calls the method twice with different locales and
     * verifies that the final built options contain the second locale.
     */
    @Test
    void setLocale_multipleCalls_lastOneOverridesPrevious() {
        // GIVEN
        // first call – should be overridden
        builder.setLocale(Locale.US);
        // WHEN
        ReadOptions built = builder.setLocale(Locale.CANADA_FRENCH).build();
        // THEN
        Locale actual = built.getConverterOptions().getLocale();
        assertEquals(Locale.CANADA_FRENCH, actual, "The locale set by the second call to setLocale should override the first");
    }
}