package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import java.lang.reflect.*;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_getDefaultWriteOptions_Test {

    /**
     * Dummy class used for alias / permanent config tests
     */
    private static class DummyClass {
    }

    private static Stream<Arguments> booleanFlagProvider() {
        return Stream.of(Arguments.of("prettyPrint", false, (Function<WriteOptions, Boolean>) WriteOptions::isPrettyPrint), Arguments.of("allowNanAndInfinity", false, (Function<WriteOptions, Boolean>) WriteOptions::isAllowNanAndInfinity), // writeEnumsAsString flag removed – no accessor in WriteOptions
        Arguments.of("writeLongsAsStrings", false, (Function<WriteOptions, Boolean>) WriteOptions::isWriteLongsAsStrings), Arguments.of("skipNullFields", false, (Function<WriteOptions, Boolean>) WriteOptions::isSkipNullFields), Arguments.of("shortMetaKeys", false, (Function<WriteOptions, Boolean>) WriteOptions::isShortMetaKeys));
    }

    /**
     * Utility that uses reflection to obtain the value of a (potentially private) field.
     *
     * @param target the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws RuntimeException if the field cannot be accessed
     */
    private static Object getFieldValue(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to read field '" + fieldName + "' from " + target, e);
        }
    }

    @Test
    @DisplayName("getDefaultWriteOptions() should never return null")
    void getDefaultWriteOptions_isNotNull() {
        WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull(defaultOptions, "The default WriteOptions instance must not be null");
    }

    @Test
    @DisplayName("getDefaultWriteOptions() should return the same instance on each call")
    void getDefaultWriteOptions_isSingleton() {
        WriteOptions firstCall = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions secondCall = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame(firstCall, secondCall, "Multiple invocations of getDefaultWriteOptions() must return the identical instance");
    }

    @Test
    @DisplayName("Default WriteOptions contains the expected configuration values")
    void defaultWriteOptions_containsExpectedValues() {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        assertFalse(defaults.isPrettyPrint(), "prettyPrint should be false by default");
        assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, getFieldValue(defaults, "dateFormat"), "dateFormat should match ISO_DATE_FORMAT");
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getFieldValue(defaults, "dateTimeFormat"), "dateTimeFormat should match ISO_DATE_TIME_FORMAT");
        assertFalse(defaults.isAllowNanAndInfinity(), "allowNanAndInfinity should be false");
        // writeEnumsAsString flag removed – no accessor to test
        assertFalse(defaults.isWriteLongsAsStrings(), "writeLongsAsStrings should be false");
        assertFalse(defaults.isSkipNullFields(), "skipNullFields should be false");
        assertFalse(defaults.isShortMetaKeys(), "shortMetaKeys should be false");
    }

    @Test
    @DisplayName("Modifying a retrieved WriteOptions does not change the static default")
    void defaultWriteOptions_isImmutableViaMutators() {
        WriteOptions original = WriteOptionsBuilder.getDefaultWriteOptions();
        // Try to call a public setter – if it exists the test will still pass because the
        // default instance must stay unchanged.
        try {
            Method setter = original.getClass().getMethod("setPrettyPrint", boolean.class);
            setter.invoke(original, true);
        } catch (NoSuchMethodException ignored) {
            // No public mutator – that's fine.
        } catch (Exception e) {
            fail("Unexpected exception while trying to mutate WriteOptions: " + e);
        }
        WriteOptions afterMutation = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame(original, afterMutation, "The default instance must remain the same object");
        assertFalse(afterMutation.isPrettyPrint(), "Even after an attempted mutation, prettyPrint must stay false");
    }

    @Test
    @DisplayName("Attempting to change a private field via reflection does not affect subsequent calls")
    void defaultWriteOptions_reflectionAttemptHasNoEffect() throws Exception {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        Field prettyPrintField = defaults.getClass().getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        prettyPrintField.setBoolean(defaults, true);
        assertTrue(prettyPrintField.getBoolean(defaults), "Reflective change should succeed on the instance");
        WriteOptions later = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame(defaults, later, "Singleton reference must be identical");
        // The builder should have defensively copied the instance; the reflective mutation
        // must not be observable through the public API.
        assertFalse(later.isPrettyPrint(), "The default WriteOptions should remain immutable; prettyPrint must stay false");
    }

    @Test
    @DisplayName("All threads receive the same instance when calling getDefaultWriteOptions() concurrently")
    void defaultWriteOptions_threadSafetySingleton() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Future<WriteOptions>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(WriteOptionsBuilder::getDefaultWriteOptions));
        }
        WriteOptions first = futures.get(0).get();
        for (Future<WriteOptions> f : futures) {
            assertSame(first, f.get(), "All threads must receive the identical WriteOptions instance");
        }
        executor.shutdownNow();
    }

    @Test
    @DisplayName("Concurrent reads do not throw exceptions")
    void defaultWriteOptions_concurrentReadNoExceptions() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Void>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                startLatch.await();
                WriteOptions opt = WriteOptionsBuilder.getDefaultWriteOptions();
                opt.isPrettyPrint();
                // date format is accessed via reflection because the getter may not exist
                getFieldValue(opt, "dateFormat");
                return null;
            }));
        }
        startLatch.countDown();
        for (Future<Void> f : futures) {
            // re‑throw any exception from the thread
            f.get();
        }
        executor.shutdownNow();
    }

    @Test
    @DisplayName("Adding a permanent alias after class init does not affect the default WriteOptions")
    void defaultWriteOptions_notAffectedByPermanentAlias() {
        WriteOptionsBuilder.addPermanentAlias(DummyClass.class, "AliasForDummy");
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) getFieldValue(defaults, "aliases");
        assertFalse(aliasMap.containsValue("AliasForDummy"), "Default WriteOptions must not contain aliases added after its creation");
    }

    @Test
    @DisplayName("Adding a permanent excluded field after class init does not affect the default WriteOptions")
    void defaultWriteOptions_notAffectedByPermanentExcludedField() {
        WriteOptionsBuilder.addPermanentExcludedField(String.class, "value");
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) getFieldValue(defaults, "excludedFields");
        Set<String> excluded = excludedMap == null ? null : excludedMap.get(String.class);
        assertTrue(excluded == null || excluded.isEmpty(), "Default WriteOptions must not contain excluded fields added after its creation");
    }

    @Test
    @DisplayName("Custom writers map is unmodifiable")
    void defaultWriteOptions_customWritersUnmodifiable() {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customWriters = (Map<Class<?>, JsonWriter.JsonClassWriter>) getFieldValue(defaults, "customWriters");
        assertThrows(UnsupportedOperationException.class, () -> customWriters.put(DummyClass.class, new JsonWriter.JsonClassWriter() {

            // The @Override annotation was removed because the interface does not declare this method
            public void write(Object obj, JsonWriter writer) {
                // no‑op
            }
        }), "Attempting to modify the custom writers map must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Field filters list is unmodifiable")
    void defaultWriteOptions_fieldFiltersUnmodifiable() {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) getFieldValue(defaults, "fieldFilters");
        assertThrows(UnsupportedOperationException.class, () -> fieldFilters.remove(0), "Attempting to modify the field filters list must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Default date format equals ISO_DATE_FORMAT constant")
    void defaultWriteOptions_dateFormatMatchesConstant() {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        assertEquals(WriteOptionsBuilder.ISO_DATE_FORMAT, getFieldValue(defaults, "dateFormat"), "dateFormat must equal WriteOptionsBuilder.ISO_DATE_FORMAT");
    }

    @Test
    @DisplayName("Default date‑time format equals ISO_DATE_TIME_FORMAT constant")
    void defaultWriteOptions_dateTimeFormatMatchesConstant() {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        assertEquals(WriteOptionsBuilder.ISO_DATE_TIME_FORMAT, getFieldValue(defaults, "dateTimeFormat"), "dateTimeFormat must equal WriteOptionsBuilder.ISO_DATE_TIME_FORMAT");
    }

    @Test
    @DisplayName("Default WriteOptions reports a non‑null class loader equal to the system loader")
    void defaultWriteOptions_classLoaderIsSystem() {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        ClassLoader loader = (ClassLoader) getFieldValue(defaults, "classLoader");
        assertNotNull(loader, "Class loader of default WriteOptions must not be null");
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        assertSame(expected, loader, "Default WriteOptions should use the thread context (system) class loader");
    }

    @ParameterizedTest(name = "Default flag {0} should be {1}")
    @MethodSource("booleanFlagProvider")
    void defaultWriteOptions_booleanFlags(String flagName, boolean expected, Function<WriteOptions, Boolean> accessor) {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        assertEquals(expected, accessor.apply(defaults), String.format("Default %s flag must be %s", flagName, expected));
    }
}
