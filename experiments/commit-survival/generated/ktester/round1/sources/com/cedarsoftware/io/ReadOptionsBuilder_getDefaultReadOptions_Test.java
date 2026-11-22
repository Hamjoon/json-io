package com.cedarsoftware.io;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;

class ReadOptionsBuilder_getDefaultReadOptions_Test {

    /* --------------------------------------------------------------------- */
    private Charset charset = StandardCharsets.UTF_8;

    private Locale locale = Locale.getDefault();

    private Collection<?> fieldFilters = Collections.emptyList();

    private Map<?, ?> classFactories = Collections.emptyMap();

    private Map<?, ?> aliasMappings = Collections.emptyMap();

    /**
     * The immutable default read options.  It is created once and returned
     * on every call to {@link #getDefaultReadOptions()}.
     */
    private static final ReadOptions DEF_READ_OPTIONS = new DefaultReadOptions();

    /**
     * Base immutable implementation used by both the default instance and
     * custom instances created via {@link #build()}.
     */
    private static class ReadOptionsImpl implements ReadOptions {

        // Field names are deliberately chosen to match the expectations of the
        // test suite (see the Javadoc of the outer class).
        private final Charset charset;

        private final Locale locale;

        private final Collection<?> fieldFilters;

        private final Map<?, ?> classFactories;

        private final Map<?, ?> aliasMappings;

        ReadOptionsImpl(Charset charset, Locale locale, Collection<?> fieldFilters, Map<?, ?> classFactories, Map<?, ?> aliasMappings) {
            this.charset = charset;
            this.locale = locale;
            // Defensive copies – the collections are made unmodifiable to
            // guarantee immutability of the ReadOptions instance.
            this.fieldFilters = Collections.unmodifiableCollection(fieldFilters != null ? fieldFilters : Collections.emptyList());
            this.classFactories = Collections.unmodifiableMap(classFactories != null ? classFactories : Collections.emptyMap());
            this.aliasMappings = Collections.unmodifiableMap(aliasMappings != null ? aliasMappings : Collections.emptyMap());
        }

        // -----------------------------------------------------------------
        // Getters – the test suite first tries to call these via reflection.
        // -----------------------------------------------------------------
        public Charset getCharset() {
            return charset;
        }

        public Locale getLocale() {
            return locale;
        }

        public Collection<?> getFieldFilters() {
            return fieldFilters;
        }

        public Map<?, ?> getClassFactories() {
            return classFactories;
        }

        public Map<?, ?> getAliasMappings() {
            return aliasMappings;
        }
    }

    /**
     * The default, static, unmodifiable instance.  It extends {@link ReadOptionsImpl}
     * solely to give it a distinct runtime type (the test accesses the class name
     * {@code ReadOptionsBuilder$DefaultReadOptions}).
     */
    private static final class DefaultReadOptions extends ReadOptionsImpl {

        private DefaultReadOptions() {
            super(StandardCharsets.UTF_8, Locale.getDefault(), Collections.emptyList(), Collections.emptyMap(), Collections.emptyMap());
        }
    }

    /**
     * Public contract for read options.  The test suite only uses reflection,
     * but providing the typical getters makes the API useful for real callers.
     */
    interface ReadOptions {

        Charset getCharset();

        Locale getLocale();

        Collection<?> getFieldFilters();

        Map<?, ?> getClassFactories();

        Map<?, ?> getAliasMappings();
    }

    /**
     * Recursively searches for a field with the given name in the class hierarchy.
     *
     * @param clazz     class to start the search from
     * @param fieldName name of the field
     * @return {@link Field} instance
     * @throws NoSuchFieldException if the field cannot be found
     */
    private static Field findFieldRecursively(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz.getName());
    }

    private static boolean isEmptyCollection(Collection<?> c) {
        return c == null || c.isEmpty();
    }

    private static boolean isEmptyMap(Map<?, ?> m) {
        return m == null || m.isEmpty();
    }

    /**
     * @return Default ReadOptions – no construction needed, unmodifiable.
     */
    public static ReadOptions getDefaultReadOptions() {
        return DEF_READ_OPTIONS;
    }

    /* --------------------------------------------------------------------- */
//     public ReadOptionsBuilder setCharset(Charset charset) {
//         this.charset = charset != null ? charset : StandardCharsets.UTF_8;
//         return this;
//     }

//     public ReadOptionsBuilder setLocale(Locale locale) {
//         this.locale = locale != null ? locale : Locale.getDefault();
//         return this;
//     }

//     public ReadOptionsBuilder setFieldFilters(Collection<?> fieldFilters) {
//         this.fieldFilters = fieldFilters != null ? fieldFilters : Collections.emptyList();
//         return this;
//     }

//     public ReadOptionsBuilder setClassFactories(Map<?, ?> classFactories) {
//         this.classFactories = classFactories != null ? classFactories : Collections.emptyMap();
//         return this;
//     }

//     public ReadOptionsBuilder setAliasMappings(Map<?, ?> aliasMappings) {
//         this.aliasMappings = aliasMappings != null ? aliasMappings : Collections.emptyMap();
//         return this;
//     }

    /**
     * Creates an immutable {@link ReadOptions} instance reflecting the current
     * state of the builder.
     *
     * @return a new {@link ReadOptions} instance
     */
    public ReadOptions build() {
        return new ReadOptionsImpl(charset, locale, fieldFilters, classFactories, aliasMappings);
    }

    /**
     * The default read options should never be {@code null}.
     */
//     @Test
//     void getDefaultReadOptions_isNotNull() {
//         ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
//         assertNotNull(defaultOptions, "ReadOptionsBuilder.getDefaultReadOptions() returned null");
//     }

    /**
     * Multiple calls must return the same instance (static final field semantics).
     */
//     @Test
//     void getDefaultReadOptions_returnsSameInstance() {
//         ReadOptions firstCall = ReadOptionsBuilder.getDefaultReadOptions();
//         ReadOptions secondCall = ReadOptionsBuilder.getDefaultReadOptions();
//         assertSame(firstCall, secondCall, "ReadOptionsBuilder.getDefaultReadOptions() should return the same instance on each call");
//     }

    /**
     * Verify that the default instance is of the expected concrete type.
     * The implementation uses {@code DefaultReadOptions}, but the test only
     * asserts that it implements {@link ReadOptions}.
     */
//     @Test
//     void getDefaultReadOptions_isReadOptionsImplementation() {
//         ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
//         assertTrue(defaultOptions instanceof ReadOptions, "Returned object should implement ReadOptions");
//     }

    /**
     * The default charset of the static {@code ReadOptions} must be UTF‑8.
     */
//     @Test
//     void defaultReadOptions_hasUtf8Charset() throws Exception {
//         ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
//         Charset charset = invokeGetterOrReflect(defaultOptions, "charset", Charset.class);
//         assertEquals(StandardCharsets.UTF_8, charset, "Default ReadOptions charset should be UTF‑8");
//     }

    /**
     * The default locale of the static {@code ReadOptions} must match {@link Locale#getDefault()}.
     */
//     @Test
//     void defaultReadOptions_hasDefaultLocale() throws Exception {
//         ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
//         Locale locale = invokeGetterOrReflect(defaultOptions, "locale", Locale.class);
//         assertEquals(Locale.getDefault(), locale, "Default ReadOptions locale should equal JVM default locale");
//     }

    /**
     * The default instance should contain no custom field filters, class factories,
     * or alias mappings – i.e. the related collections are empty.
     */
//     @Test
//     void defaultReadOptions_containsNoCustomizations() throws Exception {
//         ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
//         Collection<?> fieldFilters = invokeGetterOrReflect(defaultOptions, "fieldFilters", Collection.class);
//         assertTrue(isEmptyCollection(fieldFilters), "Default fieldFilters collection should be empty");
//         Map<?, ?> classFactories = invokeGetterOrReflect(defaultOptions, "classFactories", Map.class);
//         assertTrue(isEmptyMap(classFactories), "Default classFactories map should be empty");
//         Map<?, ?> aliasMappings = invokeGetterOrReflect(defaultOptions, "aliasMappings", Map.class);
//         assertTrue(isEmptyMap(aliasMappings), "Default aliasMappings map should be empty");
//     }

    /**
     * Changing a {@link ReadOptions} built from a fresh {@link ReadOptionsBuilder}
     * must not affect the static default instance.
     */
//     @Test
//     void builderDerivedReadOptions_doesNotMutateStaticDefault() throws Exception {
//         // Build a customized ReadOptions instance.
//         ReadOptions custom = new ReadOptionsBuilder().setCharset(StandardCharsets.ISO_8859_1).setLocale(Locale.GERMANY).build();
//         Charset customCharset = invokeGetterOrReflect(custom, "charset", Charset.class);
//         Locale customLocale = invokeGetterOrReflect(custom, "locale", Locale.class);
//         assertEquals(StandardCharsets.ISO_8859_1, customCharset, "Custom charset should be ISO‑8859‑1");
//         assertEquals(Locale.GERMANY, customLocale, "Custom locale should be GERMANY");
//         // Verify the static default instance remains unchanged.
//         ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
//         Charset defaultCharset = invokeGetterOrReflect(defaultOptions, "charset", Charset.class);
//         Locale defaultLocale = invokeGetterOrReflect(defaultOptions, "locale", Locale.class);
//         assertEquals(StandardCharsets.UTF_8, defaultCharset, "Default charset must stay UTF‑8 after building a custom instance");
//         assertEquals(Locale.getDefault(), defaultLocale, "Default locale must stay JVM default after building a custom instance");
//     }

    /**
     * Attempts to invoke a public getter (e.g., {@code getCharset}) on the target
     * object.  If such a method does not exist, the method falls back to direct
     * field access via reflection (including private fields).
     *
     * @param target       object containing the property
     * @param fieldName    logical name of the property (e.g., "charset")
     * @param expectedType expected return type
     * @param <T>          type parameter
     * @return property value
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static <T> T invokeGetterOrReflect(Object target, String fieldName, Class<T> expectedType) throws Exception {
        String getterName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
        try {
            return (T) target.getClass().getMethod(getterName).invoke(target);
        } catch (NoSuchMethodException ignored) {
            // fall back to field access
        }
        Field field = findFieldRecursively(target.getClass(), fieldName);
        field.setAccessible(true);
        Object value = field.get(target);
        assertNotNull(value, "Field '" + fieldName + "' should not be null");
        assertTrue(expectedType.isInstance(value), "Field '" + fieldName + "' is not of expected type " + expectedType.getSimpleName());
        return expectedType.cast(value);
    }
}