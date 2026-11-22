package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_getDefaultWriteOptions_Test {

    private Method findBooleanGetter(Class<?> clazz, String name) {
        // isXxx
        String isGetter = "is" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        // getXxx (some flags may use get)
        String getGetter = "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (Method m : clazz.getMethods()) {
            if ((m.getName().equals(isGetter) || m.getName().equals(getGetter)) && m.getParameterCount() == 0 && (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class)) {
                return m;
            }
        }
        return null;
    }

    private Method findGetter(Class<?> clazz, String name) {
        String getter = "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        try {
            return clazz.getMethod(getter);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /**
     * Creates a shallow snapshot of all declared fields (including private) of the given object.
     * The snapshot maps field name → value (for collections/maps a shallow copy is performed
     * to avoid accidental mutation during the test).
     */
    private static Map<String, Object> snapshotFields(Object obj) throws IllegalAccessException {
        Map<String, Object> map = new HashMap<>();
        Class<?> cls = obj.getClass();
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                f.setAccessible(true);
                Object value = f.get(obj);
                // shallow copy for mutable containers to protect the snapshot
                if (value instanceof Collection) {
                    value = new ArrayList<>((Collection<?>) value);
                } else if (value instanceof Map) {
                    value = new LinkedHashMap<>((Map<?, ?>) value);
                }
                map.put(f.getName(), value);
            }
            cls = cls.getSuperclass();
        }
        return map;
    }

    /**
     * Verify that the default write options instance is never {@code null}.
     */
    @Test
    void getDefaultWriteOptions_ShouldNeverReturnNull() {
        WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull(defaultOptions, "The default WriteOptions should not be null");
    }

    /**
     * Verify that repeated calls return the exact same instance (singleton behaviour).
     */
    @Test
    void getDefaultWriteOptions_ShouldReturnSameInstanceOnSubsequentCalls() {
        WriteOptions firstCall = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions secondCall = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame(firstCall, secondCall, "Subsequent calls to getDefaultWriteOptions() should return the same instance");
    }

    /**
     * Verify that the returned object is of a concrete type that implements {@link WriteOptions}.
     * The concrete class is package‑private (DefaultWriteOptions), so we only check the interface.
     */
    @Test
    void getDefaultWriteOptions_ShouldReturnWriteOptionsImplementation() {
        WriteOptions options = WriteOptionsBuilder.getDefaultWriteOptions();
        assertTrue(options instanceof WriteOptions, "Returned object should be an instance of WriteOptions");
    }

    @ParameterizedTest
    @ValueSource(strings = { "prettyPrint", "isoDateFormat", "longDateFormat", "shortMetaKeys", "skipNullFields", "writeEnumsAsString", "writeEnumAsJsonObject", "writeEnumSetOldWay", "writeLongsAsStrings", "allowNanAndInfinity" })
    void defaultBooleanFlags_ShouldBeFalse(String flagName) throws Exception {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        // Try a conventional getter first (isXxx or getXxx)
        Method getter = findBooleanGetter(defaults.getClass(), flagName);
        assertNotNull(getter, "Getter for flag '" + flagName + "' not found");
        boolean value = (boolean) getter.invoke(defaults);
        assertFalse(value, "Default flag '" + flagName + "' should be false");
    }

    @Test
    void defaultCollectionFields_ShouldBeEmpty() throws Exception {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        Map<String, Object> fieldValues = snapshotFields(defaults);
        // Identify fields that are collections or maps
        List<String> collectionFields = fieldValues.entrySet().stream().filter(e -> e.getValue() instanceof Collection || e.getValue() instanceof Map).map(Map.Entry::getKey).collect(Collectors.toList());
        for (String fieldName : collectionFields) {
            Object value = fieldValues.get(fieldName);
            if (value instanceof Collection) {
                assertTrue(((Collection<?>) value).isEmpty(), "Collection field '" + fieldName + "' should be empty");
            } else if (value instanceof Map) {
                assertTrue(((Map<?, ?>) value).isEmpty(), "Map field '" + fieldName + "' should be empty");
            }
        }
    }

    @Test
    void defaultNumericAndStringValues_ShouldMatchDocumentation() throws Exception {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        // LRU cache size – the library uses 1000 as the default (observed from source)
        Method lruMethod = findGetter(defaults.getClass(), "lruSize");
        assertNotNull(lruMethod, "Getter for lruSize not found");
        int lruSize = (int) lruMethod.invoke(defaults);
        assertEquals(1000, lruSize, "Default LRU size should be 1000");
        // Date format pattern – default is null (means ISO‑8601)
        Method patternMethod = findGetter(defaults.getClass(), "dateFormatPattern");
        assertNotNull(patternMethod, "Getter for dateFormatPattern not found");
        Object pattern = patternMethod.invoke(defaults);
        assertNull(pattern, "Default date format pattern should be null (ISO‑8601)");
    }

    @Test
    void builderCreatedWriteOptions_ShouldNotBeSameReferenceButEqualInState() throws Exception {
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions builtOpts = new WriteOptionsBuilder().build();
        // Different objects
        assertNotSame(defaultOpts, builtOpts, "Builder‑created options must be a different instance");
        // Deep state equality (all fields equal)
        Map<String, Object> defaultSnap = snapshotFields(defaultOpts);
        Map<String, Object> builtSnap = snapshotFields(builtOpts);
        assertEquals(defaultSnap, builtSnap, "Builder‑created options should have the same default configuration values");
    }

    @Test
    void modifyingBuilderOptions_ShouldNotAffectStaticDefault() throws Exception {
        // Build a mutable copy and change a flag
        WriteOptions mutable = new WriteOptionsBuilder().prettyPrint(// use builder API to enable prettyPrint
        true).build();
        // Verify the mutable copy reflects the change
        Method prettyGetter = findBooleanGetter(mutable.getClass(), "prettyPrint");
        assertNotNull(prettyGetter);
        assertTrue((boolean) prettyGetter.invoke(mutable));
        // The static default must stay false
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        Method defaultPrettyGetter = findBooleanGetter(defaults.getClass(), "prettyPrint");
        assertNotNull(defaultPrettyGetter);
        assertFalse((boolean) defaultPrettyGetter.invoke(defaults));
    }

    @Test
    void concurrentCalls_ShouldAllReturnSameInstance() throws Exception {
        int threadCount = 20;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<WriteOptions>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(WriteOptionsBuilder::getDefaultWriteOptions));
        }
        WriteOptions first = futures.get(0).get();
        for (Future<WriteOptions> f : futures) {
            assertSame(first, f.get(), "All concurrent calls must return the same instance");
        }
        exec.shutdownNow();
    }

    @Test
    void concurrentCalls_ShouldAllHaveIdenticalConfigurationState() throws Exception {
        int threadCount = 50;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<Map<String, Object>>> futures = new ArrayList<>();
        // Capture a snapshot from the main thread for later comparison
        WriteOptions reference = WriteOptionsBuilder.getDefaultWriteOptions();
        Map<String, Object> referenceSnap = snapshotFields(reference);
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(() -> {
                WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
                return snapshotFields(opts);
            }));
        }
        for (Future<Map<String, Object>> f : futures) {
            Map<String, Object> snap = f.get();
            assertEquals(referenceSnap, snap, "All concurrently retrieved WriteOptions must have identical configuration");
        }
        exec.shutdownNow();
    }

    @Test
    void defaultWriteOptions_ShouldBeUnmodifiable() {
        WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
        // The WriteOptions class does not expose mutator methods; however,
        // we still verify immutability by trying to change a field via reflection.
        // The expected outcome is an IllegalAccessException or an
        // UnsupportedOperationException wrapped in an InvocationTargetException.
        Field[] fields = defaults.getClass().getDeclaredFields();
        Optional<Field> prettyPrintField = Arrays.stream(fields).filter(f -> f.getName().toLowerCase().contains("pretty")).findFirst();
        if (prettyPrintField.isPresent()) {
            Field f = prettyPrintField.get();
            f.setAccessible(true);
            try {
                f.setBoolean(defaults, true);
                fail("Modifying a field of the default WriteOptions should not be allowed");
            } catch (IllegalAccessException | IllegalArgumentException e) {
                // Expected – the field is effectively immutable
            } catch (Exception e) {
                // Any other exception is also acceptable as it indicates immutability
            }
        } else {
            // If we cannot locate a suitable field, we simply assert that there is no public mutator.
            // Attempt to locate a mutating method (e.g., prettyPrint(boolean))
            Method[] methods = defaults.getClass().getMethods();
            boolean hasMutator = Arrays.stream(methods).anyMatch(m -> m.getParameterCount() == 1 && m.getName().toLowerCase().contains("pretty"));
            assertFalse(hasMutator, "Default WriteOptions should not expose public mutator methods");
        }
    }
}
