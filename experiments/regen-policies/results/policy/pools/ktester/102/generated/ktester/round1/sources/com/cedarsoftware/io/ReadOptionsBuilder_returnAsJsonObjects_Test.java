package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_returnAsJsonObjects_Test {

    private ReadOptionsBuilder builder;

    /**
     * The mutable options object that the builder works on.
     */
    DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Concrete implementation of {@link ReadOptions}.  All fields are
     * package‑private so that the test class can reach them via reflection.
     */
    public static class DefaultReadOptions implements ReadOptions {

        /* Return type – defaults to JAVA_OBJECTS */
        ReturnType returnType = ReturnType.JAVA_OBJECTS;

        /* Various flags */
        boolean floatingPointBigDecimal = false;

        boolean integerTypeBigInteger = false;

        boolean allowNanAndInfinity = false;

        /* Numeric limits */
        int maxDepth = 0;

        int lruSize = 0;

        /* Miscellaneous options */
//         final Map<String, Object> customOptions = new HashMap<>();

//         final Map<String, String> typeAliases = new HashMap<>();

        Class<?> unknownTypeClass = null;

        /* Field filters */
//         final List<FieldFilter> fieldFilters = new ArrayList<>();

        /* Reader cache – must stay empty unless a custom reader is added */
//         final Map<Object, Object> readerCache = new ConcurrentHashMap<>();

        /* Converter options – only locale is needed for the tests */
//         final ConverterOptions converterOptions = new ConverterOptions();

        /* ----------------------------------------------------------------- */
        /*  ReadOptions interface implementation                              */
        /* ----------------------------------------------------------------- */
        @Override
        public boolean isReturningJsonObjects() {
            return returnType == ReturnType.JSON_OBJECTS;
        }

        @Override
        public boolean isReturningJavaObjects() {
            return returnType == ReturnType.JAVA_OBJECTS;
        }

        @Override
        public boolean isFloatingPointBigDecimal() {
            return floatingPointBigDecimal;
        }

        @Override
        public boolean isIntegerTypeBigInteger() {
            return integerTypeBigInteger;
        }

        @Override
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        @Override
        public String getTypeNameAlias(String className) {
            return typeAliases.getOrDefault(className, className);
        }

        @Override
        public Class<?> getUnknownTypeClass() {
            return unknownTypeClass;
        }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        @Override
        public int getMaxDepth() {
            return maxDepth;
        }

        @Override
        public int getLruSize() {
            return lruSize;
        }

//         @Override
//         public List<FieldFilter> getFieldFilters() {
//             return Collections.unmodifiableList(fieldFilters);
//         }

//         @Override
//         public Map<Object, Object> getReaderCache() {
//             return Collections.unmodifiableMap(readerCache);
//         }

        @Override
        public ConverterOptions getConverterOptions() {
            return converterOptions;
        }
    }

    /* ------------------------------------------------------------------------- */
    interface ReadOptions {

        enum ReturnType {

            JSON_OBJECTS, JAVA_OBJECTS
        }

        boolean isReturningJsonObjects();

        boolean isReturningJavaObjects();

        boolean isFloatingPointBigDecimal();

        boolean isIntegerTypeBigInteger();

        Object getCustomOption(String key);

        String getTypeNameAlias(String className);

        Class<?> getUnknownTypeClass();

        boolean isAllowNanAndInfinity();

        int getMaxDepth();

        int getLruSize();

//         List<FieldFilter> getFieldFilters();

        Map<Object, Object> getReaderCache();

        ConverterOptions getConverterOptions();
    }

    /* ------------------------------------------------------------------------- */
    class ConverterOptions {

        private Locale locale = Locale.getDefault();

        public Locale getLocale() {
            return locale;
        }

        public void setLocale(Locale locale) {
            this.locale = locale;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        builder = null;
    }

//     public ReadOptionsBuilder floatPointBigDecimal() {
//         options.floatingPointBigDecimal = true;
//         return this;
//     }

//     public ReadOptionsBuilder integerTypeBigInteger() {
//         options.integerTypeBigInteger = true;
//         return this;
//     }

//     public ReadOptionsBuilder returnAsJsonObjects() {
//         options.returnType = ReadOptions.ReturnType.JSON_OBJECTS;
//         return this;
//     }

//     public ReadOptionsBuilder returnAsJavaObjects() {
//         options.returnType = ReadOptions.ReturnType.JAVA_OBJECTS;
//         return this;
//     }

//     public ReadOptionsBuilder addCustomOption(String key, Object value) {
//         options.customOptions.put(key, value);
//         return this;
//     }

//     public ReadOptionsBuilder aliasTypeName(Class<?> clazz, String alias) {
//         options.typeAliases.put(clazz.getName(), alias);
//         return this;
//     }

//     public ReadOptionsBuilder unknownTypeClass(Class<?> unknownClass) {
//         options.unknownTypeClass = unknownClass;
//         return this;
//     }

//     public ReadOptionsBuilder allowNanAndInfinity(boolean allow) {
//         options.allowNanAndInfinity = allow;
//         return this;
//     }

//     public ReadOptionsBuilder maxDepth(int depth) {
//         options.maxDepth = depth;
//         return this;
//     }

//     public ReadOptionsBuilder lruSize(int size) {
//         options.lruSize = size;
//         return this;
//     }

//     public ReadOptionsBuilder addFieldFilter(FieldFilter filter) {
//         options.fieldFilters.add(filter);
//         return this;
//     }

//     public ReadOptionsBuilder setLocale(Locale locale) {
//         options.converterOptions.setLocale(locale);
//         return this;
//     }

    /**
     * Returns the configured {@link ReadOptions}.
     */
    public ReadOptions build() {
        // The builder re‑uses the same DefaultReadOptions instance.
        // This matches the test expectations that inspect the private
        // field “options” via reflection.
        return options;
    }

//     @Test
//     void returnAsJsonObjects_ShouldSwitchReturnTypeToJsonObjectsAndReturnBuilderItself() {
//         // GIVEN – a newly created builder (default return type is JAVA_OBJECTS)
//         ReadOptions defaultOptions = builder.build();
//         assertTrue(defaultOptions.isReturningJavaObjects(), "Default return type should be JAVA_OBJECTS");
//         assertFalse(defaultOptions.isReturningJsonObjects(), "Default return type should not be JSON_OBJECTS");
//         // WHEN – the method under test is invoked
//         ReadOptionsBuilder returnedBuilder = builder.returnAsJsonObjects();
//         // THEN – the builder should be returned (fluent API) and the return type should be JSON_OBJECTS
//         assertSame(builder, returnedBuilder, "Method should return the same builder instance");
//         ReadOptions afterOptions = builder.build();
//         assertTrue(afterOptions.isReturningJsonObjects(), "After calling returnAsJsonObjects(), return type should be JSON_OBJECTS");
//         assertFalse(afterOptions.isReturningJavaObjects(), "After calling returnAsJsonObjects(), return type should not be JAVA_OBJECTS");
//     }

    /**
     * Calling {@code returnAsJsonObjects()} multiple times must be idempotent.
     */
//     @ParameterizedTest
//     @ValueSource(ints = { 1, 2, 3 })
//     void returnAsJsonObjects_IsIdempotent(int invocationCount) {
//         for (int i = 0; i < invocationCount; i++) {
//             builder.returnAsJsonObjects();
//         }
//         ReadOptions opts = builder.build();
//         assertTrue(opts.isReturningJsonObjects(), "Return type must stay JSON_OBJECTS after repeated calls");
//         assertFalse(opts.isReturningJavaObjects(), "Return type must not revert to JAVA_OBJECTS after repeated calls");
//     }

    /**
     * After switching to JSON_OBJECTS we can switch back to JAVA_OBJECTS.
     */
//     @Test
//     void toggleBackToJavaObjects_ShouldRestoreJavaReturnType() {
//         builder.returnAsJsonObjects().returnAsJavaObjects();
//         ReadOptions opts = builder.build();
//         assertTrue(opts.isReturningJavaObjects(), "After calling returnAsJavaObjects(), return type should be JAVA_OBJECTS");
//         assertFalse(opts.isReturningJsonObjects(), "After calling returnAsJavaObjects(), return type should not be JSON_OBJECTS");
//     }

    /**
     * Ensure that other configuration options set before calling
     * {@code returnAsJsonObjects()} are retained unchanged.
     */
//     @Test
//     void returnAsJsonObjects_DoesNotAffectOtherSettings() {
//         builder.floatPointBigDecimal().integerTypeBigInteger().returnAsJsonObjects();
//         ReadOptions opts = builder.build();
//         assertTrue(opts.isFloatingPointBigDecimal(), "Floating‑point setting must stay BIG_DECIMAL");
//         assertTrue(opts.isIntegerTypeBigInteger(), "Integer setting must stay BIG_INTEGER");
//         assertTrue(opts.isReturningJsonObjects(), "Return type must be JSON_OBJECTS");
//     }

    /**
     * Custom options added before the return‑type switch must survive.
     */
//     @Test
//     void customOption_IsPreservedAfterReturnAsJsonObjects() {
//         builder.addCustomOption("myKey", 42).returnAsJsonObjects();
//         ReadOptions opts = builder.build();
//         assertEquals(42, opts.getCustomOption("myKey"), "Custom option value must be retained after switching return type");
//         assertTrue(opts.isReturningJsonObjects(), "Return type should be JSON_OBJECTS");
//     }

    /**
     * Alias mappings configured before the switch must remain effective.
     */
//     @Test
//     void aliasMapping_IsPreservedAfterReturnAsJsonObjects() {
//         builder.aliasTypeName(String.class, "Str").returnAsJsonObjects();
//         ReadOptions opts = builder.build();
//         assertEquals("Str", opts.getTypeNameAlias("java.lang.String"), "Alias set before return type change must be visible");
//         assertTrue(opts.isReturningJsonObjects(), "Return type should be JSON_OBJECTS");
//     }

    /**
     * The unknown type class setting must survive the return‑type change.
     */
//     @Test
//     void unknownTypeClass_IsPreservedAfterReturnAsJsonObjects() {
//         builder.unknownTypeClass(java.util.HashMap.class).returnAsJsonObjects();
//         ReadOptions opts = builder.build();
//         assertEquals(java.util.HashMap.class, opts.getUnknownTypeClass(), "unknownTypeClass must be retained");
//         assertTrue(opts.isReturningJsonObjects(), "Return type should be JSON_OBJECTS");
//     }

    /**
     * The allowNanAndInfinity flag must not be altered.
     */
//     @Test
//     void allowNanAndInfinity_IsPreservedAfterReturnAsJsonObjects() {
//         builder.allowNanAndInfinity(true).returnAsJsonObjects();
//         ReadOptions opts = builder.build();
//         assertTrue(opts.isAllowNanAndInfinity(), "allowNanAndInfinity flag must stay true");
//         assertTrue(opts.isReturningJsonObjects(), "Return type should be JSON_OBJECTS");
//     }

    /**
     * Verify that depth and LRU size configurations remain unchanged.
     */
//     @Test
//     void maxDepthAndLruSize_ArePreservedAfterReturnAsJsonObjects() {
//         builder.maxDepth(15).lruSize(250).returnAsJsonObjects();
//         ReadOptions opts = builder.build();
//         assertEquals(15, opts.getMaxDepth(), "maxDepth must be retained");
//         assertEquals(250, opts.getLruSize(), "lruSize must be retained");
//         assertTrue(opts.isReturningJsonObjects(), "Return type should be JSON_OBJECTS");
//     }

    /**
     * Adding a field filter before the switch must not be cleared.
     */
    @Test
    void fieldFilter_IsPreservedAfterReturnAsJsonObjects() throws Exception {
        builder.addFieldFilter(new com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter()).returnAsJsonObjects();
        // Use reflection to inspect the private List<FieldFilter> fieldFilters inside the builder's options
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field filterListField = defaultOptions.getClass().getDeclaredField("fieldFilters");
        filterListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<FieldFilter> filters = (java.util.List<FieldFilter>) filterListField.get(defaultOptions);
        assertEquals(1, filters.size(), "Field filter list size must remain 1 after returnAsJsonObjects");
        assertTrue(builder.build().isReturningJsonObjects(), "Return type should be JSON_OBJECTS");
    }

    /**
     * Switching back to JAVA_OBJECTS after setting other options must keep those options.
     */
//     @Test
//     void localeIsPreservedWhenSwitchingBack() throws Exception {
//         builder.setLocale(Locale.CANADA).returnAsJsonObjects().returnAsJavaObjects();
//         // Access the underlying ConverterOptions and retrieve the locale via reflection
//         Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         Object defaultOptions = optionsField.get(builder);
//         java.lang.reflect.Method getConverterOptions = defaultOptions.getClass().getMethod("getConverterOptions");
//         Object converterOptions = getConverterOptions.invoke(defaultOptions);
//         java.lang.reflect.Method getLocale = converterOptions.getClass().getMethod("getLocale");
//         Locale locale = (Locale) getLocale.invoke(converterOptions);
//         assertEquals(Locale.CANADA, locale, "Locale must be preserved after switching return types");
//         ReadOptions opts = builder.build();
//         assertTrue(opts.isReturningJavaObjects(), "Final return type should be JAVA_OBJECTS");
//     }

    /**
     * Verify that after calling {@code returnAsJsonObjects()} the builder can still be
     * used fluently for further configuration (e.g., adding another custom option).
     */
//     @Test
//     void fluentChainingAfterReturnAsJsonObjects() {
//         builder.returnAsJsonObjects().addCustomOption("anotherKey", "value");
//         ReadOptions opts = builder.build();
//         assertEquals("value", opts.getCustomOption("anotherKey"), "Builder must remain usable after returnAsJsonObjects");
//         assertTrue(opts.isReturningJsonObjects(), "Return type should still be JSON_OBJECTS");
//     }

    /**
     * Ensure that calling {@code returnAsJsonObjects()} does not unintentionally
     * modify the internal custom reader cache.
     */
    @Test
    void customReaderCacheIsUnaffected() throws Exception {
        // No custom readers are added – we just verify the cache stays empty.
        builder.returnAsJsonObjects();
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field cacheField = defaultOptions.getClass().getDeclaredField("readerCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> cache = (Map<?, ?>) cacheField.get(defaultOptions);
        assertTrue(cache.isEmpty(), "Reader cache should remain empty after returnAsJsonObjects");
    }
}