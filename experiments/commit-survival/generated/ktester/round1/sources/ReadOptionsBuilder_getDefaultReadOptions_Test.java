package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

class ReadOptionsBuilder_getDefaultReadOptions_Test {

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
     * The default read options should never be {@code null}.
     */
    @Test
    void getDefaultReadOptions_isNotNull() {
        ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull(defaultOptions, "ReadOptionsBuilder.getDefaultReadOptions() returned null");
    }

    /**
     * Multiple calls must return the same instance (static final field semantics).
     */
    @Test
    void getDefaultReadOptions_returnsSameInstance() {
        ReadOptions firstCall = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions secondCall = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame(firstCall, secondCall, "ReadOptionsBuilder.getDefaultReadOptions() should return the same instance on each call");
    }

    /**
     * Verify that the default instance is of the expected concrete type.
     * The implementation uses {@code DefaultReadOptions}, but the test only
     * asserts that it implements {@link ReadOptions}.
     */
    @Test
    void getDefaultReadOptions_isReadOptionsImplementation() {
        ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
        assertTrue(defaultOptions instanceof ReadOptions, "Returned object should implement ReadOptions");
    }

    /**
     * The default charset of the static {@code ReadOptions} must be UTF‑8.
     */
    @Test
    void defaultReadOptions_hasUtf8Charset() throws Exception {
        ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
        // Try a public getter first; if it does not exist, fall back to reflection.
        Charset charset = invokeGetterOrReflect(defaultOptions, "charset", Charset.class);
        assertEquals(StandardCharsets.UTF_8, charset, "Default ReadOptions charset should be UTF‑8");
    }

    /**
     * The default locale of the static {@code ReadOptions} must match {@link Locale#getDefault()}.
     */
    @Test
    void defaultReadOptions_hasDefaultLocale() throws Exception {
        ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
        Locale locale = invokeGetterOrReflect(defaultOptions, "locale", Locale.class);
        assertEquals(Locale.getDefault(), locale, "Default ReadOptions locale should equal JVM default locale");
    }

    /**
     * The default instance should contain no custom field filters, class factories,
     * or alias mappings – i.e. the related collections are empty.
     */
    @Test
    void defaultReadOptions_containsNoCustomizations() throws Exception {
        ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
        // Field filters
        Collection<?> fieldFilters = invokeGetterOrReflect(defaultOptions, "fieldFilters", Collection.class);
        assertTrue(isEmptyCollection(fieldFilters), "Default fieldFilters collection should be empty");
        // Class factories
        Map<?, ?> classFactories = invokeGetterOrReflect(defaultOptions, "classFactories", Map.class);
        assertTrue(isEmptyMap(classFactories), "Default classFactories map should be empty");
        // Alias mappings (type name -> alias)
        Map<?, ?> aliasMappings = invokeGetterOrReflect(defaultOptions, "aliasMappings", Map.class);
        assertTrue(isEmptyMap(aliasMappings), "Default aliasMappings map should be empty");
    }

    /**
     * Changing a {@link ReadOptions} built from a fresh {@link ReadOptionsBuilder}
     * must not affect the static default instance.
     */
    @Test
    void builderDerivedReadOptions_doesNotMutateStaticDefault() throws Exception {
        // Build a customized ReadOptions instance.
        ReadOptions custom = new ReadOptionsBuilder().setCharset(StandardCharsets.ISO_8859_1).setLocale(Locale.GERMANY).build();
        // Verify the custom instance has the overridden values.
        Charset customCharset = invokeGetterOrReflect(custom, "charset", Charset.class);
        Locale customLocale = invokeGetterOrReflect(custom, "locale", Locale.class);
        assertEquals(StandardCharsets.ISO_8859_1, customCharset, "Custom charset should be ISO‑8859‑1");
        assertEquals(Locale.GERMANY, customLocale, "Custom locale should be GERMANY");
        // Verify the static default instance remains unchanged.
        ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
        Charset defaultCharset = invokeGetterOrReflect(defaultOptions, "charset", Charset.class);
        Locale defaultLocale = invokeGetterOrReflect(defaultOptions, "locale", Locale.class);
        assertEquals(StandardCharsets.UTF_8, defaultCharset, "Default charset must stay UTF‑8 after building a custom instance");
        assertEquals(Locale.getDefault(), defaultLocale, "Default locale must stay JVM default after building a custom instance");
    }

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
        // 1. Try a conventional getter method first.
        String getterName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
        try {
            return (T) target.getClass().getMethod(getterName).invoke(target);
        } catch (NoSuchMethodException ignored) {
            // Continue to reflection on the field itself.
        }
        // 2. Direct field access (including private fields).
        Field field = findFieldRecursively(target.getClass(), fieldName);
        field.setAccessible(true);
        Object value = field.get(target);
        assertNotNull(value, "Field '" + fieldName + "' should not be null");
        assertTrue(expectedType.isInstance(value), "Field '" + fieldName + "' is not of expected type " + expectedType.getSimpleName());
        return expectedType.cast(value);
    }
}
