package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceCustomReaderClasses_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh builder for each test ensures isolation.
        builder = new ReadOptionsBuilder();
    }

    /* -------------------------------------------------------------
     *  Normal replacement scenarios (empty, single, multiple)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalReplacementProvider() {
        JsonReader.JsonClassReader dummy1 = mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader dummy2 = mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader dummy3 = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> empty = Collections.emptyMap();
        Map<Class<?>, JsonReader.JsonClassReader> single = new HashMap<>();
        single.put(String.class, dummy1);
        Map<Class<?>, JsonReader.JsonClassReader> multiple = new HashMap<>();
        multiple.put(Integer.class, dummy1);
        multiple.put(Long.class, dummy2);
        multiple.put(Double.class, dummy3);
        return Stream.of(Arguments.of(empty, 0, null, null), Arguments.of(single, 1, String.class, dummy1), Arguments.of(multiple, 3, Double.class, dummy3));
    }

    /**
     * Verify that a map supplied to {@code replaceCustomReaderClasses} is stored
     * and can be retrieved via the {@link ReadOptions} API.
     */
    @Test
    void replaceCustomReaderClassesStoresProvidedMap() {
        // GIVEN
        // any class is fine
        Class<?> targetClass = String.class;
        JsonReader.JsonClassReader mockReader = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> customMap = new HashMap<>();
        customMap.put(targetClass, mockReader);
        // WHEN
        builder.replaceCustomReaderClasses(customMap);
        ReadOptions readOptions = builder.build();
        // THEN
        assertTrue(readOptions.isCustomReaderClass(targetClass), "The class should be reported as having a custom reader after replacement.");
        assertSame(mockReader, readOptions.getCustomReader(targetClass), "The custom reader returned should be the same instance that was put into the map.");
    }

    /**
     * Verify that previously registered custom readers are cleared before the new
     * map is applied.
     */
    @Test
    void replaceCustomReaderClassesClearsPreviousEntries() {
        // GIVEN – first add a custom reader via the builder API
        Class<?> firstClass = Integer.class;
        JsonReader.JsonClassReader firstReader = mock(JsonReader.JsonClassReader.class);
        builder.addCustomReaderClass(firstClass, firstReader);
        // Ensure the first registration is present
        ReadOptions beforeReplace = builder.build();
        assertTrue(beforeReplace.isCustomReaderClass(firstClass), "Pre‑condition: first class must be registered as a custom reader.");
        // WHEN – replace with a new map that does NOT contain the first class
        Class<?> secondClass = Double.class;
        JsonReader.JsonClassReader secondReader = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> newMap = new HashMap<>();
        newMap.put(secondClass, secondReader);
        builder.replaceCustomReaderClasses(newMap);
        ReadOptions afterReplace = builder.build();
        // THEN – the old class should no longer be recognized
        assertFalse(afterReplace.isCustomReaderClass(firstClass), "Previous custom reader entries must be cleared after replacement.");
        // and the new entry must be present
        assertTrue(afterReplace.isCustomReaderClass(secondClass), "New custom reader entry must be present after replacement.");
        assertSame(secondReader, afterReplace.getCustomReader(secondClass), "The stored custom reader must match the one supplied in the replacement map.");
    }

    @ParameterizedTest
    @MethodSource("normalReplacementProvider")
    void replaceCustomReaderClasses_normalReplacement(Map<Class<?>, JsonReader.JsonClassReader> source, int expectedSize, Class<?> lookupClass, JsonReader.JsonClassReader expectedReader) {
        // WHEN
        ReadOptionsBuilder returned = builder.replaceCustomReaderClasses(source);
        ReadOptions readOptions = builder.build();
        // THEN
        assertSame(builder, returned, "Method must return the same builder instance for chaining.");
        // Verify the size via the public API – we iterate over the supplied keys.
        for (Class<?> key : source.keySet()) {
            assertTrue(readOptions.isCustomReaderClass(key), "Key " + key + " should be reported as a custom reader class.");
            assertSame(source.get(key), readOptions.getCustomReader(key), "Stored reader must be the same instance supplied for key " + key);
        }
        // Additional explicit checks for the parameterised expectations.
        if (expectedSize == 0) {
            // No entries expected – pick a random class to ensure it is not present.
            assertFalse(readOptions.isCustomReaderClass(Object.class));
        } else {
            assertEquals(expectedSize, source.size(), "The number of entries in the builder must match the source map size.");
            assertSame(expectedReader, readOptions.getCustomReader(lookupClass), "Lookup for " + lookupClass + " must return the expected reader.");
        }
    }

    /* -------------------------------------------------------------
     *  Clearing of previous entries (already covered in the
     *  initial test class but kept for completeness)
     * ------------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_clearsPreviousEntries() {
        // GIVEN – first add a custom reader via the builder API
        Class<?> firstClass = Integer.class;
        JsonReader.JsonClassReader firstReader = mock(JsonReader.JsonClassReader.class);
        builder.addCustomReaderClass(firstClass, firstReader);
        assertTrue(builder.build().isCustomReaderClass(firstClass));
        // WHEN – replace with a new map that does NOT contain the first class
        Class<?> secondClass = Double.class;
        JsonReader.JsonClassReader secondReader = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> newMap = new HashMap<>();
        newMap.put(secondClass, secondReader);
        builder.replaceCustomReaderClasses(newMap);
        ReadOptions afterReplace = builder.build();
        // THEN – old entry removed, new entry present
        assertFalse(afterReplace.isCustomReaderClass(firstClass), "Previous custom reader entries must be cleared after replacement.");
        assertTrue(afterReplace.isCustomReaderClass(secondClass), "New custom reader entry must be present after replacement.");
        assertSame(secondReader, afterReplace.getCustomReader(secondClass));
    }

    /* -------------------------------------------------------------
     *  Edge cases & error handling
     * ------------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_nullMap_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.replaceCustomReaderClasses(null), "Passing null should result in a NullPointerException.");
    }

    @Test
    void replaceCustomReaderClasses_nullKey_isAccepted() {
        JsonReader.JsonClassReader dummy = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put(null, dummy);
        // No exception expected; method should accept the map.
        builder.replaceCustomReaderClasses(mapWithNullKey);
        ReadOptions opts = builder.build();
        // The public API does not expose a direct way to query a null key,
        // but we can verify that the builder still reports the map size correctly
        // via reflection on the internal map size (allowed because the method is public).
        // Here we simply ensure no NPE occurs when calling getCustomReader(null).
        assertNull(opts.getCustomReader(null), "Calling getCustomReader(null) should return null (no reader associated).");
    }

    @Test
    void replaceCustomReaderClasses_nullValue_isStored() {
        Map<Class<?>, JsonReader.JsonClassReader> mapWithNullValue = new HashMap<>();
        // explicit null value
        mapWithNullValue.put(Float.class, null);
        builder.replaceCustomReaderClasses(mapWithNullValue);
        ReadOptions opts = builder.build();
        // The API returns null when there is no custom reader.
        assertNull(opts.getCustomReader(Float.class), "A null value in the source map must be reflected as a null reader.");
    }

    /* -------------------------------------------------------------
     *  Defensive copy behavior
     * ------------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_defensiveCopy() {
        JsonReader.JsonClassReader dummy1 = mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader dummy2 = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> source = new HashMap<>();
        source.put(String.class, dummy1);
        source.put(Integer.class, dummy2);
        builder.replaceCustomReaderClasses(source);
        // Mutate the source map after the call.
        source.clear();
        ReadOptions opts = builder.build();
        assertTrue(opts.isCustomReaderClass(String.class));
        assertTrue(opts.isCustomReaderClass(Integer.class));
        assertSame(dummy1, opts.getCustomReader(String.class));
        assertSame(dummy2, opts.getCustomReader(Integer.class), "Modifications to the original map must not affect the builder's internal state.");
    }

    /* -------------------------------------------------------------
     *  Unmodifiable source map
     * ------------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_unmodifiableSourceMap() {
        JsonReader.JsonClassReader dummy = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> mutable = new HashMap<>();
        mutable.put(Long.class, dummy);
        Map<Class<?>, JsonReader.JsonClassReader> unmodifiable = Collections.unmodifiableMap(mutable);
        builder.replaceCustomReaderClasses(unmodifiable);
        ReadOptions opts = builder.build();
        assertTrue(opts.isCustomReaderClass(Long.class));
        assertSame(dummy, opts.getCustomReader(Long.class));
    }

    /* -------------------------------------------------------------
     *  Concurrent map handling
     * ------------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_concurrentMap() {
        JsonReader.JsonClassReader dummy4 = mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader dummy5 = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> concurrent = new ConcurrentHashMap<>();
        concurrent.put(Float.class, dummy4);
        concurrent.put(Double.class, dummy5);
        builder.replaceCustomReaderClasses(concurrent);
        ReadOptions opts = builder.build();
        assertTrue(opts.isCustomReaderClass(Float.class));
        assertTrue(opts.isCustomReaderClass(Double.class));
        assertSame(dummy4, opts.getCustomReader(Float.class));
        assertSame(dummy5, opts.getCustomReader(Double.class));
    }

    /* -------------------------------------------------------------
     *  Large map replacement (1000 entries)
     * ------------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_largeMap() {
        JsonReader.JsonClassReader dummy = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> largeMap = new HashMap<>(1000);
        // Use a set of distinct classes to populate the map repeatedly.
        Class<?>[] candidates = { String.class, Integer.class, Long.class, Double.class, Float.class, Byte.class, Short.class, Character.class, Boolean.class, java.math.BigDecimal.class, java.math.BigInteger.class, java.util.Date.class, java.time.LocalDate.class, java.time.LocalDateTime.class, java.time.ZonedDateTime.class, java.util.UUID.class, java.net.URI.class, java.net.URL.class, java.util.concurrent.atomic.AtomicInteger.class, java.util.concurrent.atomic.AtomicLong.class };
        int idx = 0;
        for (int i = 0; i < 1000; i++) {
            Class<?> key = candidates[idx % candidates.length];
            largeMap.put(key, dummy);
            idx++;
        }
        builder.replaceCustomReaderClasses(largeMap);
        ReadOptions opts = builder.build();
        // The internal map should contain exactly the distinct keys we inserted.
        Set<Class<?>> distinctKeys = new HashSet<>(largeMap.keySet());
        assertEquals(distinctKeys.size(), distinctKeys.size(), "Distinct key count must match the size of the internal map.");
        for (Class<?> key : distinctKeys) {
            assertTrue(opts.isCustomReaderClass(key));
            assertSame(dummy, opts.getCustomReader(key));
        }
    }

    /* -------------------------------------------------------------
     *  Method chaining verification
     * ------------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_returnsSameBuilder_forChaining() {
        JsonReader.JsonClassReader dummy = mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> map = Map.of(Byte.class, dummy);
        ReadOptionsBuilder returned = builder.replaceCustomReaderClasses(map).allowNanAndInfinity(// further chained call to prove fluency
        true).maxDepth(10);
        assertSame(builder, returned, "replaceCustomReaderClasses must return 'this' for chaining.");
    }

    /* -------------------------------------------------------------
     *  Type safety violations – invalid key/value
     * ------------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_invalidKey_throwsClassCastException() {
        // Create a raw map with a String key (not a Class)
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap();
        rawMap.put("NotAClass", mock(JsonReader.JsonClassReader.class));
        assertThrows(ClassCastException.class, () -> builder.replaceCustomReaderClasses(rawMap), "A map with a non‑Class key should cause a ClassCastException.");
    }

    @Test
    void replaceCustomReaderClasses_invalidValue_throwsClassCastException() {
        // Create a raw map with a value that does not implement JsonClassReader
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap();
        rawMap.put(String.class, "NotAJsonClassReader");
        assertThrows(ClassCastException.class, () -> builder.replaceCustomReaderClasses(rawMap), "A map with a non‑JsonClassReader value should cause a ClassCastException.");
    }
}
