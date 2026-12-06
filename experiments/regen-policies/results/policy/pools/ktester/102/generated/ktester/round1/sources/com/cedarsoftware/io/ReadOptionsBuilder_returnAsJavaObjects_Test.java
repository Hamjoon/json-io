package com.cedarsoftware.io;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_returnAsJavaObjects_Test {

    /**
     * Default options used when a builder is created.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /* --------------------------------------------------------------------- */
    private static final class DefaultReadOptions {

//         ReturnType returnType;

//         final Map<String, Object> customOptions = new HashMap<>();

        final ConverterOptions converterOptions = new ConverterOptions(Locale.getDefault(), StandardCharsets.UTF_8);

//         final Set<Class<?>> nonReferenceableClasses = new HashSet<>();
    }

    /* --------------------------------------------------------------------- */
    public static final class ReadOptions {

//         private final ReturnType returnType;

//         private final Map<String, Object> customOptions;

        private final ConverterOptions converterOptions;

//         private final Set<Class<?>> nonReferenceableClasses;

//         private ReadOptions(ReturnType returnType, Map<String, Object> customOptions, ConverterOptions converterOptions, Set<Class<?>> nonReferenceableClasses) {
            this.returnType = returnType;
//             this.customOptions = Collections.unmodifiableMap(customOptions);
            // already immutable
            this.converterOptions = converterOptions;
//             this.nonReferenceableClasses = Collections.unmodifiableSet(nonReferenceableClasses);
        }

        /**
         * @return true if the options are configured to return full Java objects.
         */
//         public boolean isReturningJavaObjects() {
//             return returnType == ReturnType.JAVA_OBJECTS;
//         }

        /**
         * @return true if the options are configured to return JSON‑style objects.
         */
//         public boolean isReturningJsonObjects() {
//             return returnType == ReturnType.JSON_OBJECTS;
//         }

        /**
         * Retrieve a custom option previously added via {@link ReadOptionsBuilder#addCustomOption}.
         */
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        /**
         * Access the converter‑related options (locale, charset).
         */
        public ConverterOptions getConverterOptions() {
            return converterOptions;
        }

        /**
         * Check whether a class has been registered as non‑referenceable.
         */
        public boolean isNonReferenceableClass(Class<?> clazz) {
            return nonReferenceableClasses.contains(clazz);
        }
    }

    /**
     * Simple holder for locale and charset settings.
     */
    public static final class ConverterOptions {

        private final Locale locale;

        private final Charset charset;

        private ConverterOptions(Locale locale, Charset charset) {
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
     * Set the builder to return Java objects.
     */
//     public ReadOptionsBuilder returnAsJavaObjects() {
//         options.returnType = ReturnType.JAVA_OBJECTS;
//         return this;
//     }

    /**
     * Set the builder to return JSON objects.
     */
//     public ReadOptionsBuilder returnAsJsonObjects() {
//         options.returnType = ReturnType.JSON_OBJECTS;
//         return this;
//     }

    /**
     * Add a custom option (key/value pair).
     */
//     public ReadOptionsBuilder addCustomOption(String key, Object value) {
//         options.customOptions.put(key, value);
//         return this;
//     }

    /**
     * Set the locale used by the converter.
     */
//     public ReadOptionsBuilder setLocale(Locale locale) {
//         options.converterOptions.locale = locale;
//         return this;
//     }

    /**
     * Set the charset used by the converter.
     */
//     public ReadOptionsBuilder setCharset(Charset charset) {
//         options.converterOptions.charset = charset;
//         return this;
//     }

    /**
     * Register a class as non‑referenceable.
     */
//     public ReadOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         options.nonReferenceableClasses.add(clazz);
//         return this;
//     }

    /**
     * Build an immutable {@link ReadOptions} instance based on the current state.
     */
//     public ReadOptions build() {
//         // Defensive copies to guarantee immutability of the resulting ReadOptions.
//         Map<String, Object> customCopy = new HashMap<>(options.customOptions);
//         Set<Class<?>> nonRefCopy = new HashSet<>(options.nonReferenceableClasses);
//         ConverterOptions convCopy = new ConverterOptions(options.converterOptions.locale, options.converterOptions.charset);
//         return new ReadOptions(options.returnType, customCopy, convCopy, nonRefCopy);
//     }

    /**
     * Verifies that {@code returnAsJavaObjects()} correctly changes the
     * {@link ReadOptions.ReturnType} to {@code JAVA_OBJECTS} and that the
     * resulting {@link ReadOptions} reports this via {@code isReturningJavaObjects()}.
     */
//     @Test
//     void shouldReturnJavaObjectsWhenReturnAsJavaObjectsIsCalled() {
//         // given: a fresh builder with default options
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // when: the method under test is invoked
//         ReadOptions readOptions = builder.returnAsJavaObjects().build();
//         // then: the built options must indicate Java‑object return type
//         assertTrue(readOptions.isReturningJavaObjects(), "ReadOptions should be configured to return Java objects after calling returnAsJavaObjects()");
//     }

    /**
     * Sanity check that a newly created builder (without calling the method)
     * defaults to JSON object return type.
     */
//     @Test
//     void defaultBuilderShouldReturnJsonObjects() {
//         ReadOptions readOptions = new ReadOptionsBuilder().build();
//         assertFalse(readOptions.isReturningJavaObjects(), "Default ReadOptions should not be set to return Java objects");
//         assertTrue(readOptions.isReturningJsonObjects(), "Default ReadOptions should be set to return JSON objects");
//     }

    /**
     * Default builder already uses {@code JAVA_OBJECTS}. Calling
     * {@code returnAsJavaObjects()} must keep the type as {@code JAVA_OBJECTS}
     * and return the same builder instance (method chaining).
     */
    @Test
    void defaultBuilderAlreadyJavaObjectsAndMethodChaining() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // The builder's default return type is expected to be JAVA_OBJECTS
        assertTrue(builder.build().isReturningJavaObjects(), "Builder should default to JAVA_OBJECTS");
        // Call the method and verify the same instance is returned
        ReadOptionsBuilder returned = builder.returnAsJavaObjects();
        assertSame(builder, returned, "returnAsJavaObjects() must return the same builder instance");
        // Verify the state is still JAVA_OBJECTS
        assertTrue(builder.build().isReturningJavaObjects(), "After calling returnAsJavaObjects() the builder must still report JAVA_OBJECTS");
        assertFalse(builder.build().isReturningJsonObjects(), "After calling returnAsJavaObjects() the builder must not report JSON_OBJECTS");
    }

    /**
     * Verify that a previous call to {@code returnAsJsonObjects()} is overridden
     * by {@code returnAsJavaObjects()}, switching the return type back.
     */
//     @Test
//     void returnAsJavaObjectsOverridesPreviousJsonObjectsSetting() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // Switch to JSON objects first
//         builder.returnAsJsonObjects();
//         assertTrue(builder.build().isReturningJsonObjects(), "Builder should now be configured for JSON objects");
//         // Now switch back to Java objects
//         builder.returnAsJavaObjects();
//         ReadOptions readOptions = builder.build();
//         assertTrue(readOptions.isReturningJavaObjects(), "After overriding, builder must report JAVA_OBJECTS");
//         assertFalse(readOptions.isReturningJsonObjects(), "After overriding, builder must not report JSON_OBJECTS");
//     }

    /**
     * Ensure that {@code returnAsJavaObjects()} returns the exact same builder
     * instance (reference equality) allowing fluent chaining.
     */
    @Test
    void returnAsJavaObjectsReturnsSameInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder afterCall = builder.returnAsJavaObjects();
        assertSame(builder, afterCall, "Method should return the original builder instance for chaining");
    }

    /**
     * Verify idempotence: calling {@code returnAsJavaObjects()} multiple times
     * does not change the internal state and always returns the same instance.
     */
//     @Test
//     void idempotentReturnAsJavaObjects() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         ReadOptionsBuilder first = builder.returnAsJavaObjects();
//         ReadOptionsBuilder second = builder.returnAsJavaObjects();
//         assertSame(builder, first, "First call must return the original builder");
//         assertSame(builder, second, "Second call must also return the original builder");
//         // State must remain JAVA_OBJECTS
//         ReadOptions readOptions = builder.build();
//         assertTrue(readOptions.isReturningJavaObjects(), "After repeated calls, return type must stay JAVA_OBJECTS");
//         assertFalse(readOptions.isReturningJsonObjects(), "After repeated calls, JSON_OBJECTS flag must be false");
//     }

    /**
     * Ensure that custom options added before calling {@code returnAsJavaObjects()}
     * are preserved.
     */
//     @Test
//     void preserveCustomOptionWhenSwitchingReturnType() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("myKey", 123);
//         // Switch return type
//         builder.returnAsJavaObjects();
//         ReadOptions readOptions = builder.build();
//         assertEquals(123, readOptions.getCustomOption("myKey"), "Custom option added before return type change must be retained");
//         assertTrue(readOptions.isReturningJavaObjects(), "Return type must be JAVA_OBJECTS after the call");
//     }

    /**
     * Validate that a {@link ReadOptions} instance built before a subsequent
     * mutation of the builder remains immutable with respect to its return type.
     */
//     @Test
//     void afterBuildImmutableReadOptions() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // Build with JSON objects first
//         ReadOptions jsonOptions = builder.returnAsJsonObjects().build();
//         assertTrue(jsonOptions.isReturningJsonObjects(), "First built options must be JSON_OBJECTS");
//         // Mutate builder after the build
//         builder.returnAsJavaObjects();
//         // Build again
//         ReadOptions javaOptions = builder.build();
//         // Verify the first options are unchanged
//         assertTrue(jsonOptions.isReturningJsonObjects(), "Previously built options must still report JSON_OBJECTS");
//         assertFalse(jsonOptions.isReturningJavaObjects(), "Previously built options must not report JAVA_OBJECTS");
//         // Verify the new options reflect the mutation
//         assertTrue(javaOptions.isReturningJavaObjects(), "Newly built options must report JAVA_OBJECTS");
//         assertFalse(javaOptions.isReturningJsonObjects(), "Newly built options must not report JSON_OBJECTS");
//     }

    /**
     * Confirm that {@code returnAsJavaObjects()} works correctly when placed
     * among other configuration calls, preserving all prior settings and still
     * supporting fluent chaining.
     */
//     @Test
//     void methodChainingMixed() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().setLocale(Locale.GERMANY).returnAsJavaObjects().setCharset(StandardCharsets.UTF_8).addNonReferenceableClass(String.class);
//         // Verify fluent chaining returns the same instance at each step
//         assertSame(builder, builder.setLocale(Locale.GERMANY));
//         assertSame(builder, builder.returnAsJavaObjects());
//         assertSame(builder, builder.setCharset(StandardCharsets.UTF_8));
//         assertSame(builder, builder.addNonReferenceableClass(String.class));
//         ReadOptions readOptions = builder.build();
//         // Verify the return type
//         assertTrue(readOptions.isReturningJavaObjects(), "Builder should be configured for JAVA_OBJECTS after chaining");
//         assertFalse(readOptions.isReturningJsonObjects(), "Builder should not be configured for JSON_OBJECTS after chaining");
//         // Verify locale and charset are preserved
//         assertEquals(Locale.GERMANY, readOptions.getConverterOptions().getLocale(), "Locale must be preserved through the chain");
//         assertEquals(StandardCharsets.UTF_8, readOptions.getConverterOptions().getCharset(), "Charset must be preserved through the chain");
//         // Verify non‑referenceable class registration
//         assertTrue(readOptions.isNonReferenceableClass(String.class), "String class must be registered as non‑referenceable");
//     }

    /**
     * Default builder already uses {@code JSON_OBJECTS}. Calling
     * {@code returnAsJavaObjects()} must switch the type to {@code JAVA_OBJECTS}
     * and return the same builder instance (method chaining).
     */
    @Test
    void defaultBuilderAlreadyJsonObjectsAndMethodChaining() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // The builder's default return type is expected to be JSON_OBJECTS
        assertTrue(builder.build().isReturningJsonObjects(), "Builder should default to JSON_OBJECTS");
        // Call the method and verify the same instance is returned
        ReadOptionsBuilder returned = builder.returnAsJavaObjects();
        assertSame(builder, returned, "returnAsJavaObjects() must return the same builder instance");
        // Verify the state is now JAVA_OBJECTS
        assertTrue(builder.build().isReturningJavaObjects(), "After calling returnAsJavaObjects() the builder must report JAVA_OBJECTS");
        assertFalse(builder.build().isReturningJsonObjects(), "After calling returnAsJavaObjects() the builder must not report JSON_OBJECTS");
    }
}