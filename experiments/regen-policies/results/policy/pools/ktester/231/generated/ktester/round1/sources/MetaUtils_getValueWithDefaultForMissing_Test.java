package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

class MetaUtils_getValueWithDefaultForMissing_Test {

    private Map<String, Integer> map;

    /* ---------------------------------------------------------------------- */
    static class EqualKey {

        private final String payload;

        EqualKey(String payload) {
            this.payload = payload;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof EqualKey))
                return false;
            return payload.equals(((EqualKey) o).payload);
        }

        @Override
        public int hashCode() {
            return payload.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh map for each test.
        map = new HashMap<>();
        map.put("present", 42);
        map.put("nullValue", null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the map reference.
        map.clear();
        map = null;
    }

    static Stream<Arguments> provideNormalScenarios() {
        List<Arguments> args = new ArrayList<>();
        // 1. Key exists with non‑null value
        Map<String, Integer> m1 = new HashMap<>();
        m1.put("a", 1);
        m1.put("b", 2);
        args.add(Arguments.of(m1, "a", 99, 1, null, "Key 'a' exists in the map with a non‑null value; method should return the stored value (1) instead of the default."));
        // 2. Missing key → default
        Map<String, Integer> m2 = new HashMap<>(m1);
        args.add(Arguments.of(m2, "c", 99, 99, null, "Key 'c' is absent from the map; method should return the supplied default value (99)."));
        // 3. Key present with null value
        Map<String, Object> m3 = new HashMap<>();
        m3.put("x", null);
        args.add(Arguments.of(m3, "x", "default", null, null, "Key 'x' exists but its associated value is null; method should return null (the map value) rather than the default."));
        // 4. Empty map → default
        Map<String, String> m4 = new HashMap<>();
        args.add(Arguments.of(m4, "anyKey", "fallback", "fallback", null, "Empty map – any key lookup fails, so the method returns the default value."));
        // 5. Null key not present → default
        Map<String, String> m5 = new HashMap<>();
        m5.put("nullKey", "value");
        args.add(Arguments.of(m5, null, "defaultForNullKey", "defaultForNullKey", null, "Lookup with a null key; map does not contain a null key, therefore the default value is returned."));
        // 6. Null key not present, default also null → null
        Map<String, Object> m6 = new HashMap<>();
        m6.put("nullKey", "value");
        m6.put("nullKey2", null);
        args.add(Arguments.of(m6, null, null, null, null, "Lookup with a null key where defaultValue is also null; method should return null (the default) because the map lacks the null key."));
        // 7. Null map → NPE
        args.add(Arguments.of(null, "any", "def", null, NullPointerException.class, "Passing a null map should cause a NullPointerException when `containsKey` is invoked."));
        // 8. Explicit null key with a value
        Map<Object, String> m8 = new HashMap<>();
        m8.put(null, "nullKeyValue");
        args.add(Arguments.of(m8, null, "defaultForNullKey", "nullKeyValue", null, "Map contains an explicit null key with a non‑null value; lookup with a null key should return that stored value rather than the default."));
        // 9. Value type mismatch → ClassCastException
        Map<String, String> m9 = new HashMap<>();
        m9.put("number", "123");
        args.add(Arguments.of(m9, "number", 0, null, ClassCastException.class, "Map stores a String value but the generic default type is Integer; the cast to V fails, so a ClassCastException is expected."));
        // 10. Key exists, default null → map value
        Map<String, String> m10 = new HashMap<>();
        m10.put("present", "value");
        args.add(Arguments.of(m10, "present", null, "value", null, "Key exists and its associated value is non‑null while the supplied default is null; the method must return the map value."));
        // 11. Key exists with null value, default null → null
        Map<String, Object> m11 = new HashMap<>();
        m11.put("nullKey", null);
        args.add(Arguments.of(m11, "nullKey", null, null, null, "Map contains the key but its value is null; even though the default is also null, the method returns the map's null value."));
        // 12. Singleton (unmodifiable) map
        Map<String, String> m12 = Collections.singletonMap("only", "single");
        args.add(Arguments.of(m12, "only", "fallback", "single", null, "Lookup in an unmodifiable (singleton) map; the key is present, so the stored value should be returned."));
        // 13. Custom key class with proper equals()
        EqualKey customKey = new EqualKey("customKey");
        Map<EqualKey, String> m13 = new HashMap<>();
        m13.put(customKey, "customValue");
        EqualKey lookupKey = new EqualKey("customKey");
        args.add(Arguments.of(m13, lookupKey, "default", "customValue", null, "The map uses a custom key class that overrides equals() to compare based on an internal payload. Passing a different instance with the same payload should be considered equal, causing the method to return the associated value."));
        return args.stream();
    }

    static Stream<Arguments> provideExceptionScenarios() {
        List<Arguments> args = new ArrayList<>();
        // Hashtable – null key not allowed
        Hashtable<String, Integer> ht = new Hashtable<>();
        ht.put("a", 1);
        args.add(Arguments.of(ht, null, 99, NullPointerException.class, "Hashtable does not permit null keys; passing a null key triggers NullPointerException in containsKey."));
        // ConcurrentHashMap – null key not allowed
        ConcurrentHashMap<String, Integer> chm = new ConcurrentHashMap<>();
        chm.put("a", 1);
        args.add(Arguments.of(chm, null, 99, NullPointerException.class, "ConcurrentHashMap disallows null keys; method should throw NullPointerException when the key is null."));
        // TreeMap – incompatible key type causes ClassCastException
        TreeMap<Integer, String> tm = new TreeMap<>();
        tm.put(1, "one");
        args.add(Arguments.of(tm, "stringKey", "default", ClassCastException.class, "TreeMap expects keys that are mutually comparable. Supplying a String key for a TreeMap keyed by Integer causes a ClassCastException during containsKey."));
        return args.stream();
    }

    @Test
    void returnsDefaultWhenKeyIsMissing() {
        // GIVEN
        String missingKey = "missing";
        Integer defaultValue = 99;
        // WHEN
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, missingKey, defaultValue);
        // THEN
        assertEquals(defaultValue, result, "When the key is not present, the method should return the supplied default value.");
    }

    @Test
    void returnsValueWhenKeyIsPresent() {
        // GIVEN
        String existingKey = "present";
        // should be ignored because key exists
        Integer defaultValue = 0;
        // WHEN
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, existingKey, defaultValue);
        // THEN
        assertEquals(42, result, "When the key is present, the method should return the associated map value.");
    }

    @Test
    void returnsNullWhenKeyIsPresentWithNullValue() {
        // GIVEN
        String keyWithNull = "nullValue";
        // should be ignored
        Integer defaultValue = 123;
        // WHEN
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, keyWithNull, defaultValue);
        // THEN
        assertNull(result, "When the key exists but its value is null, the method should return null (not the default).");
    }

    @Test
    void throwsNullPointerExceptionWhenMapIsNull() {
        // GIVEN
        Map<String, Integer> nullMap = null;
        String anyKey = "any";
        Integer defaultValue = 5;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MetaUtils.getValueWithDefaultForMissing(nullMap, anyKey, defaultValue), "Calling the method with a null map should throw NullPointerException.");
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {5}")
    @MethodSource("provideNormalScenarios")
    void testNormalScenarios(Object mapObj, Object key, Object defaultValue, Object expectedResult, Class<? extends Throwable> expectedException, String description) {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) mapObj;
        if (expectedException != null) {
            assertThrows(expectedException, () -> MetaUtils.getValueWithDefaultForMissing(map, key, defaultValue), description);
        } else {
            Object result = MetaUtils.getValueWithDefaultForMissing(map, key, defaultValue);
            assertEquals(expectedResult, result, description);
        }
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideExceptionScenarios")
    void testExceptionScenarios(Object mapObj, Object key, Object defaultValue, Class<? extends Throwable> expectedException, String description) {
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) mapObj;
        assertThrows(expectedException, () -> MetaUtils.getValueWithDefaultForMissing(map, key, defaultValue), description);
    }
}