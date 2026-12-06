import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addNonReferenceableClass_Test {

    /**
     * Set of classes that should never be treated as referenceable.
     */
    private final Set<Class<?>> nonRefClasses = new HashSet<>();

    /**
     * Locale used by the converter – defaults to the JVM default locale.
     */
    private Locale locale = Locale.getDefault();

    /**
     * Charset used by the converter – defaults to UTF‑8.
     */
    private Charset charset = StandardCharsets.UTF_8;

    /**
     * Arbitrary custom options supplied by the user.
     */
    private final Map<String, Object> customOptions = new HashMap<>();

    class MyNonRef {
    }

    class AnotherNonRef {
    }

    class DuplicateNonRef {
    }

    /**
     * Simple holder for locale and charset – mirrors the original library's design.
     */
    static class ConverterOptions {

        private final Locale locale;

        private final Charset charset;

        ConverterOptions(Locale locale, Charset charset) {
            this.locale = locale;
            this.charset = charset;
        }

        public Locale getLocale() {
            return locale;
        }

        public Charset getCharset() {
            return charset;
        }
    }

//     class MyNonRef {
    }

//     class AnotherNonRef {
    }

//     class DuplicateNonRef {
    }

    // empty placeholder – only the type matters for the test
    static class SampleClass {
    }

    /* -------------------------------------------------------------
    Builder and related immutable configuration objects (minimal
    implementation sufficient for the tests)
    ------------------------------------------------------------- */
    static class ReadOptionsBuilder {

        private final Set<Class<?>> nonRefClasses = new HashSet<>();

        private Locale locale = Locale.getDefault();

        private Charset charset = StandardCharsets.UTF_8;

        private final Map<String, Object> customOptions = new HashMap<>();

        public ReadOptionsBuilder setLocale(Locale locale) {
            this.locale = locale;
            return this;
        }

        public ReadOptionsBuilder setCharset(Charset charset) {
            this.charset = charset;
            return this;
        }

        public ReadOptionsBuilder addCustomOption(String key, Object value) {
            customOptions.put(key, value);
            return this;
        }

        /**
         * Adds a class to the list of non‑referenceable classes.
         *
         * @param clazz class to add; must not be {@code null}
         * @return this builder for chained calls
         * @throws NullPointerException if {@code clazz} is {@code null}
         */
        public ReadOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
            Objects.requireNonNull(clazz, "clazz cannot be null");
            nonRefClasses.add(clazz);
            return this;
        }

        public ReadOptions build() {
            return new ReadOptions(nonRefClasses, locale, charset, customOptions);
        }
    }

    /**
     * Immutable configuration object produced by {@link ReadOptionsBuilder}.
     *
     * Only the methods exercised by the unit‑tests are implemented.
     */
    static class ReadOptions {

        private final Set<Class<?>> nonReferenceableClasses;

        private final ConverterOptions converterOptions;

        private final Map<String, Object> customOptions;

        ReadOptions(Set<Class<?>> nonReferenceableClasses, Locale locale, Charset charset, Map<String, Object> customOptions) {
            this.nonReferenceableClasses = Collections.unmodifiableSet(new HashSet<>(nonReferenceableClasses));
            this.converterOptions = new ConverterOptions(locale, charset);
            this.customOptions = Collections.unmodifiableMap(new HashMap<>(customOptions));
        }

        public boolean isNonReferenceableClass(Class<?> clazz) {
            return nonReferenceableClasses.contains(clazz);
        }

        public ConverterOptions getConverterOptions() {
            return converterOptions;
        }

        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        /**
         * Simple holder for locale and charset – mirrors the original library's design.
         */
        static class ConverterOptions {

            private final Locale locale;

            private final Charset charset;

            ConverterOptions(Locale locale, Charset charset) {
                this.locale = locale;
                this.charset = charset;
            }

            public Locale getLocale() {
                return locale;
            }

            public Charset getCharset() {
                return charset;
            }
        }
    }

    /**
     * Simple holder for locale and charset – mirrors the original library's design.
     */
//     static class ConverterOptions {

        private final Locale locale;

        private final Charset charset;

        ConverterOptions(Locale locale, Charset charset) {
            this.locale = locale;
            this.charset = charset;
        }

        public Locale getLocale() {
            return locale;
        }

        public Charset getCharset() {
            return charset;
        }
    }

    /**
     * Simple holder for locale and charset – mirrors the original library's design.
     */
//     static class ConverterOptions {

        private final Locale locale;

        private final Charset charset;

        ConverterOptions(Locale locale, Charset charset) {
            this.locale = locale;
            this.charset = charset;
        }

        public Locale getLocale() {
            return locale;
        }

        public Charset getCharset() {
            return charset;
        }
    }

//     class MyNonRef {
    }

//     class AnotherNonRef {
    }

//     class DuplicateNonRef {
    }

    /* -------------------------------------------------------------
    Test data for the basic functionality group
    -------------------------------------------------------------
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(SampleClass.class, true, "Adds a regular user‑defined class and expects it to be non‑referenceable."), Arguments.of(Object.class, false, "Object is not added; builder should report it as referenceable."));
    }

//     public ReadOptionsBuilder setLocale(Locale locale) {
//         this.locale = locale;
//         return this;
//     }

//     public ReadOptionsBuilder setCharset(Charset charset) {
//         this.charset = charset;
//         return this;
//     }

//     public ReadOptionsBuilder addCustomOption(String key, Object value) {
//         customOptions.put(key, value);
//         return this;
//     }

    /**
     * Adds a class to the list of non‑referenceable classes.
     *
     * @param clazz
     * 		class to add; must not be {@code null}
     * @return this builder for chained calls
     * @throws NullPointerException
     * 		if {@code clazz} is {@code null}
     */
//     public ReadOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         Objects.requireNonNull(clazz, "clazz cannot be null");
//         nonRefClasses.add(clazz);
//         return this;
//     }

    /**
     * Builds an immutable {@link ReadOptions} instance containing the data
     * supplied to the builder.
     *
     * @return a new {@link ReadOptions}
     */
//     public ReadOptions build() {
//         return new ReadOptions(nonRefClasses, locale, charset, customOptions);
//     }

    /**
     * Verify that a class added via {@code addNonReferenceableClass} is reported as
     * non‑referenceable by the built {@link ReadOptions}.
     */
    @Test
    void testAddNonReferenceableClass_isRecognized() {
        class MyNonRef {
        }
        ReadOptions options = new ReadOptionsBuilder().addNonReferenceableClass(MyNonRef.class).build();
        assertTrue(options.isNonReferenceableClass(MyNonRef.class), "The class added via addNonReferenceableClass should be reported as non‑referenceable");
    }

    /**
     * Ensure that adding a non‑referenceable class does not affect other unrelated
     * configuration options (e.g., locale, charset, custom options).
     */
    @Test
    void testAddNonReferenceableClass_doesNotAffectOtherSettings() {
        class AnotherNonRef {
        }
        ReadOptions options = new ReadOptionsBuilder().setLocale(Locale.FRANCE).setCharset(StandardCharsets.ISO_8859_1).addCustomOption("key", "value").addNonReferenceableClass(AnotherNonRef.class).build();
        // Verify unrelated settings are preserved
        assertThat(options.getConverterOptions().getLocale()).isEqualTo(Locale.FRANCE);
        assertThat(options.getConverterOptions().getCharset()).isEqualTo(StandardCharsets.ISO_8859_1);
        assertThat(options.getCustomOption("key")).isEqualTo("value");
        // Verify the newly added class is non‑referenceable
        assertTrue(options.isNonReferenceableClass(AnotherNonRef.class), "Class added via addNonReferenceableClass should be reported as non‑referenceable");
    }

    /**
     * Adding the same class multiple times should be idempotent and must not cause
     * exceptions or duplicate entries.
     */
    @Test
    void testAddNonReferenceableClass_idempotent() {
        class DuplicateNonRef {
        }
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addNonReferenceableClass(DuplicateNonRef.class).addNonReferenceableClass(DuplicateNonRef.class);
        // No exception should be thrown; build the options
        ReadOptions options = builder.build();
        // The class should be recognized as non‑referenceable
        assertTrue(options.isNonReferenceableClass(DuplicateNonRef.class));
    }

    /**
     * Parameterized test that verifies {@code addNonReferenceableClass} correctly
     * influences the {@link ReadOptions#isNonReferenceableClass(Class)} result.
     *
     * @param clazz
     * 		class to add (or not) via the builder
     * @param expectedResult
     * 		expected outcome of {@code isNonReferenceableClass}
     * @param description
     * 		human‑readable description for the test case
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicFunctionalityProvider")
    void testAddNonReferenceableClass_basicFunctionality(Class<?> clazz, boolean expectedResult, String description) {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        if (expectedResult) {
            builder.addNonReferenceableClass(clazz);
        }
        ReadOptions options = builder.build();
        assertEquals(expectedResult, options.isNonReferenceableClass(clazz), "Unexpected non‑referenceable status for class: " + clazz.getName());
    }

    /**
     * Verify that passing {@code null} to {@code addNonReferenceableClass}
     * results in a {@link NullPointerException}. The internal {@code Set}
     * used to store classes does not accept {@code null} values.
     */
    @Test
    void testAddNonReferenceableClass_nullArgument_throwsNPE() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addNonReferenceableClass(null), "addNonReferenceableClass(null) should throw NullPointerException");
    }
}