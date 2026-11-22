package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SingletonMap_equals_Test {

    private SingletonMap<String, String> mapUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Each test will create its own instance as needed
        mapUnderTest = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references
        mapUnderTest = null;
    }

    static Stream<Arguments> selfEqualityProvider() {
        return Stream.of(arguments(new SingletonMap<>("singletonMapInstance", "any")));
    }

    static Stream<Arguments> nonMapProvider() {
        return Stream.of(arguments("some string"), arguments(null));
    }

    static Stream<Arguments> emptyMapProvider() {
        return Stream.of(arguments(Collections.emptyMap()), arguments(new HashMap<>()), arguments(new TreeMap<>()));
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        mapUnderTest = new SingletonMap<>("key", "value");
        assertTrue(mapUnderTest.equals(mapUnderTest), "Map should be equal to itself");
    }

    @Test
    void equalsNonMapObject_returnsFalse() {
        mapUnderTest = new SingletonMap<>("k", "v");
        assertFalse(mapUnderTest.equals("not a map"), "Map should not be equal to a non‑Map object");
    }

    @Test
    void equalsNullObject_returnsFalse() {
        mapUnderTest = new SingletonMap<>("k", "v");
        assertFalse(mapUnderTest.equals(null), "Map should not be equal to null");
    }

    @Test
    void equalsDifferentSize_returnsFalse() {
        mapUnderTest = new SingletonMap<>("k", "v");
        Map<String, String> other = new HashMap<>();
        other.put("k", "v");
        other.put("extra", "value");
        assertFalse(mapUnderTest.equals(other), "Maps with different sizes should not be equal");
    }

    @Test
    void equalsEmptyBothMaps_keyUninitialized_returnsTrue() {
        // SingletonMap created with default constructor -> key == UNINITIALIZED, size == 0
        mapUnderTest = new SingletonMap<>();
        Map<String, String> other = new HashMap<>();
        assertTrue(mapUnderTest.equals(other), "Two empty maps should be equal");
    }

    @Test
    void equalsEmptyBothMaps_nullKeyAndValue_returnsTrue() {
        // Constructor with null arguments also results in UNINITIALIZED state
        mapUnderTest = new SingletonMap<>(null, null);
        Map<String, String> other = new HashMap<>();
        assertTrue(mapUnderTest.equals(other), "Two empty maps (null key/value) should be equal");
    }

    @Test
    void equalsSameSizeKeyMissingInOther_returnsFalse() {
        mapUnderTest = new SingletonMap<>("present", "value");
        Map<String, String> other = new HashMap<>();
        other.put("different", "value");
        assertFalse(mapUnderTest.equals(other), "Maps with same size but different keys should not be equal");
    }

    @Test
    void equalsSameSizeKeyPresentValueDifferent_returnsFalse() {
        mapUnderTest = new SingletonMap<>("key", "value1");
        Map<String, String> other = new HashMap<>();
        other.put("key", "value2");
        assertFalse(mapUnderTest.equals(other), "Maps with same key but different values should not be equal");
    }

    @Test
    void equalsSameSizeKeyAndValueMatch_returnsTrue() {
        mapUnderTest = new SingletonMap<>("key", "value");
        Map<String, String> other = new HashMap<>();
        other.put("key", "value");
        assertTrue(mapUnderTest.equals(other), "Maps with identical key/value should be equal");
    }

    // ---------- SelfEquality ----------
    @ParameterizedTest(name = "SelfEquality case {index}")
    @MethodSource("selfEqualityProvider")
    void selfEquality(SingletonMap<String, String> subject) {
        assertTrue(subject.equals(subject), "Map should be equal to itself via the `o == this` branch");
    }

    // ---------- EqualityWithNonMap ----------
    @ParameterizedTest(name = "EqualityWithNonMap case {index}: {0}")
    @MethodSource("nonMapProvider")
    void equalityWithNonMap(Object other) {
        mapUnderTest = new SingletonMap<>("k", "v");
        assertFalse(mapUnderTest.equals(other), "Argument is not a Map; equals should return false");
    }

    // ---------- EqualityWithEmptyMaps ----------
    @ParameterizedTest(name = "EqualityWithEmptyMaps case {index}: {0}")
    @MethodSource("emptyMapProvider")
    void equalityWithEmptyMaps(Map<String, String> other) {
        // uninitialized -> empty
        mapUnderTest = new SingletonMap<>();
        assertTrue(mapUnderTest.equals(other), "Both maps are empty; should be equal");
    }

    // ---------- EqualityWithEmptyVsNonEmpty ----------
    @Test
    void equalityWithEmptyVsNonEmpty_returnsFalse() {
        // empty
        mapUnderTest = new SingletonMap<>();
        Map<String, String> other = Collections.singletonMap("key", "value");
        assertFalse(mapUnderTest.equals(other), "Empty SingletonMap vs non‑empty map should be false");
    }

    // ---------- EqualityWithSameEntry ----------
    @Test
    void equalityWithSameEntry_returnsTrue() {
        mapUnderTest = new SingletonMap<>("k", "v");
        Map<String, String> other = Collections.singletonMap("k", "v");
        assertTrue(mapUnderTest.equals(other), "Identical single entry maps should be equal");
    }

    // ---------- EqualityWithDifferentKey ----------
    @Test
    void equalityWithDifferentKey_returnsFalse() {
        mapUnderTest = new SingletonMap<>("k", "v");
        Map<String, String> other = Collections.singletonMap("different", "v");
        assertFalse(mapUnderTest.equals(other), "Same size but different key should be false");
    }

    // ---------- EqualityWithDifferentValue ----------
    @Test
    void equalityWithDifferentValue_returnsFalse() {
        mapUnderTest = new SingletonMap<>("k", "v");
        Map<String, String> other = Collections.singletonMap("k", "different");
        assertFalse(mapUnderTest.equals(other), "Same key but different value should be false");
    }

    // ---------- EqualityWhenThisValueIsNull_NullPointerException ----------
    @Test
    void equalityWhenThisValueIsNull_throwsNPE() {
        // This map has a non‑null value; the *other* map returns null for the key,
        // causing a NPE when the implementation does m.get(key).equals(value)
        mapUnderTest = new SingletonMap<>("k", "v");
        Map<String, String> other = Collections.singletonMap("k", null);
        assertThrows(NullPointerException.class, () -> mapUnderTest.equals(other), "Calling equals when the other map returns null for the key should throw NPE");
    }

    // ---------- EqualityWhenOtherValueIsNull_NullPointerException ----------
    @Test
    void equalityWhenOtherValueIsNull_throwsNPE() {
        // This map stores a null value; the other map has a non‑null value.
        // The implementation calls m.get(key).equals(value) where value is null,
        // leading to NPE because m.get(key) is non‑null but .equals(null) is fine.
        // However the described bug is the reverse: the other map returns null,
        // so we test the same situation as above for completeness.
        mapUnderTest = new SingletonMap<>("k", null);
        Map<String, String> other = Collections.singletonMap("k", "v");
        assertThrows(NullPointerException.class, () -> mapUnderTest.equals(other), "Calling equals when this map's value is null should throw NPE");
    }
}
