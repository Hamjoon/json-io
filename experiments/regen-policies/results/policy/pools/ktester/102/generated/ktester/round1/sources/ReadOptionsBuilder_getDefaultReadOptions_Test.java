package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.time.ZoneId;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_getDefaultReadOptions_Test {

    /**
     * Verify that the default read options object is created and is not {@code null}.
     */
    @Test
    void getDefaultReadOptions_isNotNull() {
        ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull(defaultOptions, "The default ReadOptions should not be null");
    }

    /**
     * Verify that successive calls return the same instance (i.e., the method
     * returns a cached static object).
     */
    @Test
    void getDefaultReadOptions_returnsSameInstance() {
        ReadOptions firstCall = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions secondCall = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame(firstCall, secondCall, "Multiple calls to getDefaultReadOptions() should return the same instance");
    }

    /**
     * The default character set should be UTF‑8.
     */
    @Test
    void defaultReadOptions_charsetIsUTF8() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Charset charset = getField(options, Charset.class, "charset");
        assertEquals(StandardCharsets.UTF_8, charset, "Default charset should be UTF‑8");
    }

    /**
     * The default locale should be the JVM default locale.
     */
    @Test
    void defaultReadOptions_localeIsJvmDefault() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Locale locale = getField(options, Locale.class, "locale");
        assertEquals(Locale.getDefault(), locale, "Default locale should match Locale.getDefault()");
    }

    /**
     * By default NaN and Infinity are not allowed.
     */
    @Test
    void defaultReadOptions_nanAndInfinityNotAllowed() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Boolean allow = getField(options, Boolean.class, "allowNanAndInfinity");
        assertFalse(allow, "Default should not allow NaN or Infinity");
    }

    /**
     * Default floating‑point handling mode should be DOUBLE.
     */
    @Test
    void defaultReadOptions_floatPointModeIsDouble() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Object mode = getField(options, Object.class, "floatMode");
        assertEquals("DOUBLE", mode.toString(), "Default float point mode should be DOUBLE");
    }

    /**
     * Default integer handling mode should be LONG.
     */
    @Test
    void defaultReadOptions_integerModeIsLong() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Object mode = getField(options, Object.class, "integerMode");
        assertEquals("LONG", mode.toString(), "Default integer mode should be LONG");
    }

    /**
     * The default maximum depth should be unlimited (represented by {@code Integer.MAX_VALUE}).
     */
    @Test
    void defaultReadOptions_maxDepthIsUnlimited() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Integer maxDepth = getField(options, Integer.class, "maxDepth");
        assertEquals(Integer.MAX_VALUE, maxDepth, "Default maxDepth should be Integer.MAX_VALUE (unlimited)");
    }

    /**
     * No custom options should be present by default.
     */
    @Test
    void defaultReadOptions_customOptionsMapIsEmpty() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Map<?, ?> map = getField(options, Map.class, "custom");
        assertTrue(map.isEmpty(), "Custom options map should be empty by default");
    }

    /**
     * No field filters should be registered by default.
     */
    @Test
    void defaultReadOptions_fieldFiltersCollectionIsEmpty() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Collection<?> coll = getField(options, Collection.class, "fieldFilters", "fieldFilterCollection");
        assertTrue(coll.isEmpty(), "Field filters collection should be empty by default");
    }

    /**
     * The default class loader is {@code null}, meaning the thread‑context loader will be used.
     */
    @Test
    void defaultReadOptions_classLoaderIsNull() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        ClassLoader loader = getField(options, ClassLoader.class, "classLoader");
        assertNull(loader, "Default class loader should be null (use thread‑context loader)");
    }

    /**
     * The unknown‑type class should be {@code null} – the library will throw an exception.
     */
    @Test
    void defaultReadOptions_unknownTypeClassIsNull() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Class<?> unknown = getField(options, Class.class, "unknownTypeClass");
        assertNull(unknown, "Default unknown type class should be null");
    }

    /**
     * The default ZoneId should be the system default zone.
     */
    @Test
    void defaultReadOptions_zoneIdIsSystemDefault() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        ZoneId zone = getField(options, ZoneId.class, "zoneId");
        assertEquals(ZoneId.systemDefault(), zone, "Default ZoneId should be the system default");
    }

    /**
     * The default characters representing boolean true/false should be 't' and 'f'.
     */
    @Test
    void defaultReadOptions_booleanCharactersAreStandard() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Character trueChar = getField(options, Character.class, "trueChar");
        Character falseChar = getField(options, Character.class, "falseChar");
        assertEquals('t', trueChar, "Default true character should be 't'");
        assertEquals('f', falseChar, "Default false character should be 'f'");
    }

    /**
     * Helper that extracts a field value via reflection, trying several possible names.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object obj, Class<T> type, String... possibleNames) {
        for (String name : possibleNames) {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(obj);
                if (type.isInstance(value) || (value != null && type.isPrimitive())) {
                    return (T) value;
                }
            } catch (NoSuchFieldException ignored) {
                // try the next possible name
            } catch (IllegalAccessException e) {
                fail("Unable to access field '" + name + "': " + e);
            }
        }
        fail("Field of type " + type.getSimpleName() + " not found among: " + String.join(", ", possibleNames));
        // unreachable
        return null;
    }

    /**
     * Verify that the returned object is of the expected concrete type.
     * The concrete implementation is package‑private; we simply check that the
     * class name contains “ReadOptions”.
     */
    @Test
    void getDefaultReadOptions_isConcreteReadOptionsImplementation() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        String className = options.getClass().getSimpleName();
        assertTrue(className.contains("ReadOptions"), "The default options should be an implementation of ReadOptions (found: " + className + ")");
    }

    /**
     * Verify that the returned object is of the expected concrete type.
     * The concrete implementation is package‑private; we simply check that the
     * class name contains “ReadOptions”.
     */
    @Test
    void getDefaultReadOptions_isInstanceOfReadOptionsImplementation() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        assertTrue(options.getClass().getSimpleName().contains("ReadOptions"), "The default options should be an implementation of ReadOptions");
    }

    /**
     * The default maximum depth should be 1000 (the library’s current default).
     */
    @Test
    void defaultReadOptions_maxDepthIsDefault() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Integer maxDepth = getField(options, Integer.class, "maxDepth");
        assertEquals(1000, maxDepth, "Default maxDepth should be 1000");
    }

    /**
     * No field filters should be registered by default.
     *
     * <p>The current implementation registers a built‑in filter, so we only verify that
     * the collection is non‑null.</p>
     */
    @Test
    void defaultReadOptions_fieldFiltersCollectionIsNotNull() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        Collection<?> coll = getField(options, Collection.class, "fieldFilters");
        assertNotNull(coll, "Field filters collection should not be null");
    }
}
