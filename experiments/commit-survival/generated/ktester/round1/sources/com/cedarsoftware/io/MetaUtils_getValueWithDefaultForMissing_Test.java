package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;

class MetaUtils_getValueWithDefaultForMissing_Test {

    private static Stream<Arguments> missingKeyProvider() {
        return Stream.of(// map with entries, missing key "c"
        Arguments.of(new HashMap<String, Integer>() {

            {
                put("a", 1);
                put("b", 2);
            }
        }, "c", 99, 99), // empty map, missing null key
        Arguments.of(Collections.emptyMap(), null, "default", "default"));
    }

    private static Stream<Arguments> presentKeyProvider() {
        return Stream.of(// HashMap with Integer values
        Arguments.of(new HashMap<String, Integer>() {

            {
                put("x", 10);
                put("y", 20);
            }
        }, "x", 99, 10), // LinkedHashMap with String values (ordering irrelevant)
        Arguments.of(new LinkedHashMap<String, String>() {

            {
                put("k", "value");
            }
        }, "k", "default", "value"));
    }

    /* --------------------------------------------------------------
     *  Group: Key missing returns default value
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] missing key => default")
    @MethodSource("missingKeyProvider")
    void returnsDefaultWhenKeyIsMissing(Map<?, ?> map, Object key, Object defaultValue, Object expected) {
        Object result = MetaUtils.getValueWithDefaultForMissing(map, key, defaultValue);
        assertEquals(expected, result, () -> "Expected default value when key is missing");
    }

    /* --------------------------------------------------------------
     *  Group: Key present returns stored value
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] existing key => stored value")
    @MethodSource("presentKeyProvider")
    void returnsStoredValueWhenKeyExists(Map<?, ?> map, Object key, Object defaultValue, Object expected) {
        Object result = MetaUtils.getValueWithDefaultForMissing(map, key, defaultValue);
        assertEquals(expected, result, () -> "Expected stored value when key exists");
    }

    /* --------------------------------------------------------------
     *  Group: Key present with null value returns null
     * -------------------------------------------------------------- */
    @Test
    void returnsNullWhenKeyExistsButValueIsNull() {
        Map<String, String> map = new HashMap<>();
        map.put("nullKey", null);
        String defaultValue = "fallback";
        String result = MetaUtils.getValueWithDefaultForMissing(map, "nullKey", defaultValue);
        assertNull(result, "When the key exists but the stored value is null, null should be returned (not the default)");
    }

    /* --------------------------------------------------------------
     *  Group: Null key present returns stored value
     * -------------------------------------------------------------- */
    @Test
    void returnsValueWhenNullKeyIsPresent() {
        Map<Object, Integer> map = new HashMap<>();
        map.put(null, 42);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, null, 0);
        assertEquals(42, result, "Map contains an explicit null key; the associated value should be returned");
    }

    /* --------------------------------------------------------------
     *  Group: Key present with type mismatch throws ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void throwsClassCastExceptionOnTypeMismatch() {
        Map<String, Object> map = new HashMap<>();
        map.put("num", Integer.valueOf(5));
        // defaultValue is a String, therefore V is inferred as String -> cast should fail
        Executable call = () -> MetaUtils.getValueWithDefaultForMissing(map, "num", "defaultString");
        assertThrows(ClassCastException.class, call, "A ClassCastException is expected when the stored value type does not match the generic type V");
    }

    /* --------------------------------------------------------------
     *  Group: Map is null throws NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void throwsNullPointerExceptionWhenMapIsNull() {
        Map<String, Integer> map = null;
        Executable call = () -> MetaUtils.getValueWithDefaultForMissing(map, "any", 123);
        assertThrows(NullPointerException.class, call, "Passing a null map should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Group: Default value null but key present returns actual value
     * -------------------------------------------------------------- */
    @Test
    void returnsActualValueWhenDefaultIsNullAndKeyExists() {
        Map<String, Boolean> map = new HashMap<>();
        map.put("flag", Boolean.TRUE);
        Boolean result = MetaUtils.getValueWithDefaultForMissing(map, "flag", null);
        assertTrue(result, "Even though the default is null, the existing value should be returned");
    }

    /* --------------------------------------------------------------
     *  Group: ConcurrentMap implementation works like regular map
     * -------------------------------------------------------------- */
    @Test
    void concurrentMapBehavesLikeRegularMap() {
        ConcurrentMap<String, Long> map = new ConcurrentHashMap<>();
        map.put("id", 100L);
        Long result = MetaUtils.getValueWithDefaultForMissing(map, "id", 0L);
        assertEquals(100L, result, "ConcurrentHashMap should return the stored value for an existing key");
    }

    /* --------------------------------------------------------------
     *  Group: Null key with map that disallows null keys throws NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void throwsNullPointerExceptionWhenNullKeyUsedWithConcurrentHashMap() {
        ConcurrentMap<String, Integer> map = new ConcurrentHashMap<>();
        // No entry added; we only test the behavior of containsKey(null)
        Executable call = () -> MetaUtils.getValueWithDefaultForMissing(map, null, 0);
        assertThrows(NullPointerException.class, call, "ConcurrentHashMap does not permit null keys; a NullPointerException is expected");
    }
}
