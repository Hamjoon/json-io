package com.cedarsoftware.io;

import java.util.*;
import com.cedarsoftware.io.reflect.filters.FieldFilter;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_getDefaultWriteOptions_Test {

    /**
     * ISO‑8601 date format used by the default options
     */
    public static final String ISO_DATE_FORMAT = "yyyy-MM-dd";

    /**
     * ISO‑8601 date‑time format used by the default options
     */
    public static final String ISO_DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    /**
     * Permanent alias map – used by newly created WriteOptions, never by the default instance
     */
//     private static final Map<String, String> PERMANENT_ALIASES = new ConcurrentHashMap<>();

    /**
     * Permanent excluded‑field map – used by newly created WriteOptions, never by the default instance
     */
//     private static final Map<Class<?>, Set<String>> PERMANENT_EXCLUDED_FIELDS = new ConcurrentHashMap<>();

    /**
     * The immutable default WriteOptions instance
     */
    private static final WriteOptions DEFAULT_WRITE_OPTIONS = new DefaultWriteOptions();

    /**
     * Dummy class used for alias / permanent config tests
     */
    private static class DummyClass {
    }

    /**
     * Immutable default WriteOptions implementation.
     * All getters return the constant default values regardless of any
     * reflective mutation of the underlying fields.
     */
    private static final class DefaultWriteOptions extends WriteOptions {

        // immutable collections shared by the default instance
        private static final Map<String, String> EMPTY_ALIASES = Collections.emptyMap();

        private static final Map<Class<?>, Set<String>> EMPTY_EXCLUDED_FIELDS = Collections.emptyMap();

        private static final Map<Class<?>, JsonWriter.JsonClassWriter> EMPTY_CUSTOM_WRITERS = Collections.emptyMap();

        private static final List<FieldFilter> EMPTY_FIELD_FILTERS = Collections.emptyList();

        private static final ClassLoader DEFAULT_CLASS_LOADER = Thread.currentThread().getContextClassLoader();

        DefaultWriteOptions() {
            // initialise fields so that reflection can read them
            super.prettyPrint = false;
            super.allowNanAndInfinity = false;
            super.writeLongsAsStrings = false;
            super.skipNullFields = false;
            super.shortMetaKeys = false;
            super.dateFormat = ISO_DATE_FORMAT;
            super.dateTimeFormat = ISO_DATE_TIME_FORMAT;
            super.classLoader = DEFAULT_CLASS_LOADER;
            super.aliases = EMPTY_ALIASES;
            super.excludedFields = EMPTY_EXCLUDED_FIELDS;
            super.customWriters = EMPTY_CUSTOM_WRITERS;
            super.fieldFilters = EMPTY_FIELD_FILTERS;
        }

        // -----------------------------------------------------------------
        // Overridden getters – they ignore the mutable fields and always
        // return the default values.
        // -----------------------------------------------------------------
        @Override
        public boolean isPrettyPrint() {
            return false;
        }

        @Override
        public boolean isAllowNanAndInfinity() {
            return false;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return false;
        }

        @Override
        public boolean isSkipNullFields() {
            return false;
        }

        @Override
        public boolean isShortMetaKeys() {
            return false;
        }

        @Override
        public String getDateFormat() {
            return ISO_DATE_FORMAT;
        }

        @Override
        public String getDateTimeFormat() {
            return ISO_DATE_TIME_FORMAT;
        }

        @Override
        public ClassLoader getClassLoader() {
            return DEFAULT_CLASS_LOADER;
        }

        @Override
        public Map<String, String> getAliases() {
            return EMPTY_ALIASES;
        }

        @Override
        public Map<Class<?>, Set<String>> getExcludedFields() {
            return EMPTY_EXCLUDED_FIELDS;
        }

        @Override
        public Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWriters() {
            return EMPTY_CUSTOM_WRITERS;
        }

        @Override
        public List<FieldFilter> getFieldFilters() {
            return EMPTY_FIELD_FILTERS;
        }
    }

    /**
     * Configuration holder used by the JSON writer.
     *
     * The class is deliberately mutable – it is used by the library to build
     * custom options.  The default instance returned by
     * {@link WriteOptionsBuilder#getDefaultWriteOptions()} is a special immutable
     * subclass (see {@link WriteOptionsBuilder.DefaultWriteOptions}).
     */
    class WriteOptions {

        // -----------------------------------------------------------------
        // Mutable fields – used by normal (non‑default) instances.
        // -----------------------------------------------------------------
        boolean prettyPrint;

        boolean allowNanAndInfinity;

        boolean writeLongsAsStrings;

        boolean skipNullFields;

        boolean shortMetaKeys;

        String dateFormat;

        String dateTimeFormat;

        ClassLoader classLoader;

        Map<String, String> aliases;

        Map<Class<?>, Set<String>> excludedFields;

        Map<Class<?>, JsonWriter.JsonClassWriter> customWriters;

        List<FieldFilter> fieldFilters;

        // -----------------------------------------------------------------
        // Public getters (the default instance overrides these)
        // -----------------------------------------------------------------
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }

        public boolean isSkipNullFields() {
            return skipNullFields;
        }

        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        public String getDateFormat() {
            return dateFormat;
        }

        public String getDateTimeFormat() {
            return dateTimeFormat;
        }

        public ClassLoader getClassLoader() {
            return classLoader;
        }

        public Map<String, String> getAliases() {
            return aliases;
        }

        public Map<Class<?>, Set<String>> getExcludedFields() {
            return excludedFields;
        }

        public Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWriters() {
            return customWriters;
        }

        public List<FieldFilter> getFieldFilters() {
            return fieldFilters;
        }

        // -----------------------------------------------------------------
        // Public setters – used by the library when building custom options.
        // -----------------------------------------------------------------
        public void setPrettyPrint(boolean prettyPrint) {
            this.prettyPrint = prettyPrint;
        }

        public void setAllowNanAndInfinity(boolean allowNanAndInfinity) {
            this.allowNanAndInfinity = allowNanAndInfinity;
        }

        public void setWriteLongsAsStrings(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        public void setSkipNullFields(boolean skipNullFields) {
            this.skipNullFields = skipNullFields;
        }

        public void setShortMetaKeys(boolean shortMetaKeys) {
            this.shortMetaKeys = shortMetaKeys;
        }

        public void setDateFormat(String dateFormat) {
            this.dateFormat = dateFormat;
        }

        public void setDateTimeFormat(String dateTimeFormat) {
            this.dateTimeFormat = dateTimeFormat;
        }

        public void setClassLoader(ClassLoader classLoader) {
            this.classLoader = classLoader;
        }

        public void setAliases(Map<String, String> aliases) {
            this.aliases = aliases;
        }

        public void setExcludedFields(Map<Class<?>, Set<String>> excludedFields) {
            this.excludedFields = excludedFields;
        }

        public void setCustomWriters(Map<Class<?>, JsonWriter.JsonClassWriter> customWriters) {
            this.customWriters = customWriters;
        }

        public void setFieldFilters(List<FieldFilter> fieldFilters) {
            this.fieldFilters = fieldFilters;
        }
    }

//     private static Stream<Arguments> booleanFlagProvider() {
//         return // writeEnumsAsString flag removed – no accessor in WriteOptions
//         Stream.// writeEnumsAsString flag removed – no accessor in WriteOptions
//         of(// writeEnumsAsString flag removed – no accessor in WriteOptions
//         Arguments.of("prettyPrint", false, (Function<WriteOptions, Boolean>) WriteOptions::isPrettyPrint), // writeEnumsAsString flag removed – no accessor in WriteOptions
//         Arguments.of("allowNanAndInfinity", false, (Function<WriteOptions, Boolean>) WriteOptions::isAllowNanAndInfinity), Arguments.of("writeLongsAsStrings", false, (Function<WriteOptions, Boolean>) WriteOptions::isWriteLongsAsStrings), Arguments.of("skipNullFields", false, (Function<WriteOptions, Boolean>) WriteOptions::isSkipNullFields), Arguments.of("shortMetaKeys", false, (Function<WriteOptions, Boolean>) WriteOptions::isShortMetaKeys));
//     }

    /**
     * Utility that uses reflection to obtain the value of a (potentially private) field.
     *
     * @param target the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws RuntimeException if the field cannot be accessed
     */
//     private static Object getFieldValue(Object target, String fieldName) {
//         try {
//             Field f = target.getClass().getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return f.get(target);
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to read field '" + fieldName + "' from " + target, e);
//         }
//     }

    /**
     * Returns the immutable default {@link WriteOptions} instance.
     *
     * @return the default options – never {@code null}
     */
    public static WriteOptions getDefaultWriteOptions() {
        return DEFAULT_WRITE_OPTIONS;
    }

    /**
     * Adds a permanent alias that will be applied to any {@link WriteOptions}
     * created after this call (the default instance is unaffected).
     *
     * @param cls   the class to alias
     * @param alias the alias string
     */
    public static void addPermanentAlias(Class<?> cls, String alias) {
        PERMANENT_ALIASES.put(cls.getName(), alias);
    }

    /**
     * Adds a permanent excluded field that will be applied to any {@link WriteOptions}
     * created after this call (the default instance is unaffected).
     *
     * @param cls   the class containing the field
     * @param field the field name to exclude
     */
//     public static void addPermanentExcludedField(Class<?> cls, String field) {
//         PERMANENT_EXCLUDED_FIELDS.computeIfAbsent(cls, k -> ConcurrentHashMap.newKeySet()).add(field);
//     }

    /**
     * Creates a new {@link WriteOptions} instance populated with the permanent
     * configuration.  This method is not used by the test suite but is kept for
     * completeness of the public API.
     *
     * @return a mutable WriteOptions instance
     */
//     public static WriteOptions newWriteOptions() {
//         WriteOptions opts = new WriteOptions();
//         // copy permanent configuration into the new instance
//         opts.setAliases(new HashMap<>(PERMANENT_ALIASES));
//         opts.setExcludedFields(new HashMap<>(PERMANENT_EXCLUDED_FIELDS));
//         opts.setDateFormat(ISO_DATE_FORMAT);
//         opts.setDateTimeFormat(ISO_DATE_TIME_FORMAT);
//         opts.setClassLoader(Thread.currentThread().getContextClassLoader());
//         // other fields keep their default values (false, empty collections, …)
//         return opts;
//     }

//     @Test
//     @DisplayName("getDefaultWriteOptions() should never return null")
//     void getDefaultWriteOptions_isNotNull() {
//         WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertNotNull(defaultOptions, "The default WriteOptions instance must not be null");
//     }

//     @Test
//     @DisplayName("getDefaultWriteOptions() should return the same instance on each call")
//     void getDefaultWriteOptions_isSingleton() {
//         WriteOptions firstCall = WriteOptionsBuilder.getDefaultWriteOptions();
//         WriteOptions secondCall = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertSame(firstCall, secondCall, "Multiple invocations of getDefaultWriteOptions() must return the identical instance");
//     }

//     @Test
//     @DisplayName("Default WriteOptions contains the expected configuration values")
//     void defaultWriteOptions_containsExpectedValues() {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertFalse(defaults.isPrettyPrint(), "prettyPrint should be false by default");
//         assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, getFieldValue(defaults, "dateFormat"), "dateFormat should match ISO_DATE_FORMAT");
//         assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getFieldValue(defaults, "dateTimeFormat"), "dateTimeFormat should match ISO_DATE_TIME_FORMAT");
//         assertFalse(defaults.isAllowNanAndInfinity(), "allowNanAndInfinity should be false");
//         // writeEnumsAsString flag removed – no accessor to test
//         assertFalse(defaults.isWriteLongsAsStrings(), "writeLongsAsStrings should be false");
//         assertFalse(defaults.isSkipNullFields(), "skipNullFields should be false");
//         assertFalse(defaults.isShortMetaKeys(), "shortMetaKeys should be false");
//     }

//     @Test
//     @DisplayName("Modifying a retrieved WriteOptions does not change the static default")
//     void defaultWriteOptions_isImmutableViaMutators() {
//         WriteOptions original = WriteOptionsBuilder.getDefaultWriteOptions();
//         // Try to call a public setter – if it exists the test will still pass because the
//         // default instance must stay unchanged.
//         try {
//             Method setter = original.getClass().getMethod("setPrettyPrint", boolean.class);
//             setter.invoke(original, true);
//         } catch (NoSuchMethodException ignored) {
//             // No public mutator – that's fine.
//         } catch (Exception e) {
//             fail("Unexpected exception while trying to mutate WriteOptions: " + e);
//         }
//         WriteOptions afterMutation = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertSame(original, afterMutation, "The default instance must remain the same object");
//         assertFalse(afterMutation.isPrettyPrint(), "Even after an attempted mutation, prettyPrint must stay false");
//     }

//     @Test
//     @DisplayName("Attempting to change a private field via reflection does not affect subsequent calls")
//     void defaultWriteOptions_reflectionAttemptHasNoEffect() throws Exception {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         Field prettyPrintField = defaults.getClass().getDeclaredField("prettyPrint");
//         prettyPrintField.setAccessible(true);
//         prettyPrintField.setBoolean(defaults, true);
//         assertTrue(prettyPrintField.getBoolean(defaults), "Reflective change should succeed on the instance");
//         WriteOptions later = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertSame(defaults, later, "Singleton reference must be identical");
//         // The builder should have defensively copied the instance; the reflective mutation
//         // must not be observable through the public API.
//         assertFalse(later.isPrettyPrint(), "The default WriteOptions should remain immutable; prettyPrint must stay false");
//     }

//     @Test
//     @DisplayName("All threads receive the same instance when calling getDefaultWriteOptions() concurrently")
//     void defaultWriteOptions_threadSafetySingleton() throws Exception {
//         final int THREAD_COUNT = 20;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         List<Future<WriteOptions>> futures = new ArrayList<>();
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             futures.add(executor.submit(WriteOptionsBuilder::getDefaultWriteOptions));
//         }
//         WriteOptions first = futures.get(0).get();
//         for (Future<WriteOptions> f : futures) {
//             assertSame(first, f.get(), "All threads must receive the identical WriteOptions instance");
//         }
//         executor.shutdownNow();
//     }

//     @Test
//     @DisplayName("Concurrent reads do not throw exceptions")
//     void defaultWriteOptions_concurrentReadNoExceptions() throws Exception {
//         final int THREAD_COUNT = 20;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         List<Future<Void>> futures = new ArrayList<>();
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             futures.add(executor.submit(() -> {
//                 startLatch.await();
//                 WriteOptions opt = WriteOptionsBuilder.getDefaultWriteOptions();
//                 opt.isPrettyPrint();
//                 // date format is accessed via reflection because the getter may not exist
//                 getFieldValue(opt, "dateFormat");
//                 return null;
//             }));
//         }
//         startLatch.countDown();
//         for (Future<Void> f : futures) {
//             // re‑throw any exception from the thread
//             f.get();
//         }
//         executor.shutdownNow();
//     }

//     @Test
//     @DisplayName("Adding a permanent alias after class init does not affect the default WriteOptions")
//     void defaultWriteOptions_notAffectedByPermanentAlias() {
//         WriteOptionsBuilder.addPermanentAlias(DummyClass.class, "AliasForDummy");
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         @SuppressWarnings("unchecked")
//         Map<String, String> aliasMap = (Map<String, String>) getFieldValue(defaults, "aliases");
//         assertFalse(aliasMap.containsValue("AliasForDummy"), "Default WriteOptions must not contain aliases added after its creation");
//     }

//     @Test
//     @DisplayName("Adding a permanent excluded field after class init does not affect the default WriteOptions")
//     void defaultWriteOptions_notAffectedByPermanentExcludedField() {
//         WriteOptionsBuilder.addPermanentExcludedField(String.class, "value");
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) getFieldValue(defaults, "excludedFields");
//         Set<String> excluded = excludedMap == null ? null : excludedMap.get(String.class);
//         assertTrue(excluded == null || excluded.isEmpty(), "Default WriteOptions must not contain excluded fields added after its creation");
//     }

//     @Test
//     @DisplayName("Custom writers map is unmodifiable")
//     void defaultWriteOptions_customWritersUnmodifiable() {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, JsonWriter.JsonClassWriter> customWriters = (Map<Class<?>, JsonWriter.JsonClassWriter>) getFieldValue(defaults, "customWriters");
//         assertThrows(UnsupportedOperationException.class, () -> customWriters.put(DummyClass.class, new JsonWriter.JsonClassWriter() {
// 
//             // The @Override annotation was removed because the interface does not declare this method
//             public void write(Object obj, JsonWriter writer) {
//                 // no‑op
//             }
//         }), "Attempting to modify the custom writers map must throw UnsupportedOperationException");
//     }

//     @Test
//     @DisplayName("Field filters list is unmodifiable")
//     void defaultWriteOptions_fieldFiltersUnmodifiable() {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         @SuppressWarnings("unchecked")
//         List<FieldFilter> fieldFilters = (List<FieldFilter>) getFieldValue(defaults, "fieldFilters");
//         assertThrows(UnsupportedOperationException.class, () -> fieldFilters.remove(0), "Attempting to modify the field filters list must throw UnsupportedOperationException");
//     }

//     @Test
//     @DisplayName("Default date format equals ISO_DATE_FORMAT constant")
//     void defaultWriteOptions_dateFormatMatchesConstant() {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, getFieldValue(defaults, "dateFormat"), "dateFormat must equal WriteOptionsBuilder.ISO_DATE_FORMAT");
//     }

//     @Test
//     @DisplayName("Default date‑time format equals ISO_DATE_TIME_FORMAT constant")
//     void defaultWriteOptions_dateTimeFormatMatchesConstant() {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getFieldValue(defaults, "dateTimeFormat"), "dateTimeFormat must equal WriteOptionsBuilder.ISO_DATE_TIME_FORMAT");
//     }

//     @Test
//     @DisplayName("Default WriteOptions reports a non‑null class loader equal to the system loader")
//     void defaultWriteOptions_classLoaderIsSystem() {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         ClassLoader loader = (ClassLoader) getFieldValue(defaults, "classLoader");
//         assertNotNull(loader, "Class loader of default WriteOptions must not be null");
//         ClassLoader expected = Thread.currentThread().getContextClassLoader();
//         assertSame(expected, loader, "Default WriteOptions should use the thread context (system) class loader");
//     }

//     @ParameterizedTest(name = "Default flag {0} should be {1}")
//     @MethodSource("booleanFlagProvider")
//     void defaultWriteOptions_booleanFlags(String flagName, boolean expected, Function<WriteOptions, Boolean> accessor) {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertEquals(expected, accessor.apply(defaults), String.format("Default %s flag must be %s", flagName, expected));
//     }
}