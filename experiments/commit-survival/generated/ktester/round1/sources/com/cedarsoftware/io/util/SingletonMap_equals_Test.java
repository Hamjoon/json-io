package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonMap_equals_Test {

    private SingletonMap<String, Integer> singletonMap;

    @BeforeEach
    void setupBeforeEach() {
        // default instance (empty) for tests that need it
        singletonMap = new SingletonMap<>();
    }

    @Test
    void equalsSameInstance() {
        assertTrue(singletonMap.equals(singletonMap), "Map should be equal to itself");
    }

    @Test
    void equalsNull() {
        assertFalse(singletonMap.equals(null), "Map should not be equal to null");
    }

    @Test
    void equalsNonMapObject() {
        assertFalse(singletonMap.equals("not a map"), "Map should not be equal to a non‑Map object");
    }

    @Test
    void emptySingletonMapEqualsEmptyMap() {
        Map<String, Integer> empty = Collections.emptyMap();
        assertTrue(singletonMap.equals(empty), "Empty SingletonMap should equal an empty Map");
    }

    @Test
    void emptySingletonMapNotEqualToNonEmptyMap() {
        singletonMap = new SingletonMap<>("key", 1);
        Map<String, Integer> empty = Collections.emptyMap();
        assertFalse(singletonMap.equals(empty), "Non‑empty SingletonMap should not equal an empty Map");
    }

    @Test
    void differentSizeMapsAreNotEqual() {
        singletonMap = new SingletonMap<>("a", 1);
        Map<String, Integer> larger = new HashMap<>();
        larger.put("a", 1);
        larger.put("b", 2);
        assertFalse(singletonMap.equals(larger), "Maps with different sizes must not be equal");
    }

    @Test
    void sameSizeDifferentKeyNotEqual() {
        singletonMap = new SingletonMap<>("a", 1);
        Map<String, Integer> other = Collections.singletonMap("b", 1);
        assertFalse(singletonMap.equals(other), "Maps with same size but different keys must not be equal");
    }

    @Test
    void sameKeyDifferentValueNotEqual() {
        singletonMap = new SingletonMap<>("a", 1);
        Map<String, Integer> other = Collections.singletonMap("a", 2);
        assertFalse(singletonMap.equals(other), "Maps with same key but different values must not be equal");
    }

    @Test
    void sameKeyAndValueAreEqual() {
        singletonMap = new SingletonMap<>("a", 1);
        Map<String, Integer> other = Collections.singletonMap("a", 1);
        assertTrue(singletonMap.equals(other), "Maps with identical key/value should be equal");
    }

    @Test
    void uninitializedKeyIgnoresContainmentCheck() {
        // key is UNINITIALIZED, size() == 0, any empty map should be equal
        Map<String, Integer> empty = Collections.emptyMap();
        assertTrue(singletonMap.equals(empty), "When key is UNINITIALIZED, equality should rely only on size");
    }

    /**
     * SingletonMap holds a non‑null key with a null value.
     * The other map contains the same key with a non‑null value.
     * Expected result: false (no NPE because m.get(key) is non‑null).
     */
    @Test
    void singletonMapNullValueOtherMapNonNullValue() {
        // SingletonMap with null value
        singletonMap = new SingletonMap<>("k", null);
        Map<String, String> other = Collections.singletonMap("k", "nonNull");
        assertFalse(singletonMap.equals(other), "Null value in SingletonMap vs non‑null value in other map should return false");
    }

    /**
     * Both maps contain the same key and both values are null.
     * The implementation calls m.get(key).equals(value) which
     * results in a NullPointerException because m.get(key) returns null.
     */
    @Test
    void bothMapsNullValueThrowsNPE() {
        singletonMap = new SingletonMap<>("k", null);
        Map<String, String> other = Collections.singletonMap("k", null);
        assertThrows(NullPointerException.class, () -> singletonMap.equals(other), "Both maps returning null for the same key should cause NPE");
    }

    /**
     * SingletonMap has a non‑null value, but the other map contains the same key
     * mapped to null. The call m.get(key).equals(value) dereferences a null,
     * causing a NullPointerException.
     */
    @Test
    void otherMapNullValueThrowsNPE() {
        singletonMap = new SingletonMap<>("k", 42);
        Map<String, Integer> other = new HashMap<>();
        other.put("k", null);
        assertThrows(NullPointerException.class, () -> singletonMap.equals(other), "Other map returning null for the key should cause NPE");
    }

    /**
     * SingletonMap is populated with a null key and a non‑null value.
     * The other map contains the same null key but maps it to null.
     * During equals, m.get(null) returns null and .equals(value) throws NPE.
     */
    @Test
    void nullKeyInSingletonMapOtherMapNullValueThrowsNPE() {
        singletonMap = new SingletonMap<>(null, 99);
        Map<String, Integer> other = new HashMap<>();
        other.put(null, null);
        assertThrows(NullPointerException.class, () -> singletonMap.equals(other), "Null key with other map returning null should cause NPE");
    }

    /**
     * Equality when both maps are empty but the SingletonMap has been
     * instantiated with a key/value pair that are both UNINITIALIZED.
     * This mirrors the behaviour of the default constructor.
     */
    @Test
    void emptySingletonMapEqualsEmptyMapWhenUninitialized() {
        // singletonMap is freshly created in @BeforeEach (key == UNINITIALIZED)
        Map<String, Integer> empty = Collections.emptyMap();
        assertTrue(singletonMap.equals(empty), "Empty SingletonMap (uninitialized) should equal an empty map");
    }
}
