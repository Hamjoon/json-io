package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class SingletonMap_equals_Test {

    /**
     * Fixtures used by several test cases **
     */
    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> singletonMap;

    private Map<String, String> javaSingletonMap;

    private Map<String, String> differentKeyMap;

    private Map<String, String> differentValueMap;

    private Map<String, String> largerMap;

    @BeforeEach
    void setupBeforeEach() {
        // Empty SingletonMap – represents an “uninitialized” map.
        emptyMap = new SingletonMap<>();
        // Normal singleton map with a key/value pair.
        singletonMap = new SingletonMap<>("k", "v");
        // Java’s built‑in singleton map with the same entry.
        javaSingletonMap = Collections.singletonMap("k", "v");
        // Maps that differ either by key or by value.
        differentKeyMap = Collections.singletonMap("x", "v");
        differentValueMap = Collections.singletonMap("k", "x");
        // A map that contains more than one entry.
        largerMap = new LinkedHashMap<>();
        largerMap.put("k", "v");
        largerMap.put("x", "y");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the garbage collector in long test runs.
        emptyMap = null;
        singletonMap = null;
        javaSingletonMap = null;
        differentKeyMap = null;
        differentValueMap = null;
        largerMap = null;
    }

    @Test
    void equalsIsReflexive() {
        assertTrue(emptyMap.equals(emptyMap), "An object must be equal to itself");
        assertTrue(singletonMap.equals(singletonMap), "An object must be equal to itself");
    }

    @Test
    void equalsHandlesNullAndNonMapObjects() {
        assertFalse(emptyMap.equals(null), "Should return false when compared with null");
        assertFalse(singletonMap.equals("some string"), "Should return false when compared with a non‑Map");
    }

    @Test
    void emptyMapEqualsJavaEmptyMap() {
        assertTrue(emptyMap.equals(Collections.emptyMap()), "Empty SingletonMap must equal Java empty map");
        assertTrue(Collections.emptyMap().equals(emptyMap), "Java empty map must equal Empty SingletonMap");
    }

    @Test
    void singletonMapEqualsJavaSingletonMap() {
        assertTrue(singletonMap.equals(javaSingletonMap), "SingletonMap should equal a Java singleton map with same entry");
        assertTrue(javaSingletonMap.equals(singletonMap), "Java singleton map should equal SingletonMap with same entry");
    }

    @Test
    void singletonMapNotEqualWhenKeyDiffers() {
        assertFalse(singletonMap.equals(differentKeyMap), "Maps with different keys must not be equal");
    }

    @Test
    void singletonMapNotEqualWhenValueDiffers() {
        assertFalse(singletonMap.equals(differentValueMap), "Maps with different values must not be equal");
    }

    @Test
    void singletonMapNotEqualWhenSizeDiffers() {
        assertFalse(singletonMap.equals(largerMap), "Maps with different sizes must not be equal");
    }

    @Test
    void emptyMapNotEqualWhenComparedWithNonEmptyMap() {
        assertFalse(emptyMap.equals(javaSingletonMap), "Empty map must not equal a non‑empty map");
    }

    @Test
    void equalsWhenKeyIsUninitializedButMapHasEntry() {
        // The internal key is UNINITIALIZED for an empty SingletonMap.
        // According to the implementation, equality is based solely on size when the key is UNINITIALIZED.
        // Therefore, an empty SingletonMap should be equal to any other empty map, but not to a non‑empty map.
        assertTrue(emptyMap.equals(Collections.emptyMap()));
        assertFalse(emptyMap.equals(Collections.singletonMap("any", "value")));
    }

    /**
     * Verify that a populated SingletonMap is not equal to an empty map.
     */
    @Test
    void singletonMapNotEqualWhenComparedWithEmptyMap() {
        Map<String, String> emptyJavaMap = Collections.emptyMap();
        assertFalse(singletonMap.equals(emptyJavaMap), "A SingletonMap with an entry must not be equal to an empty map");
    }

    /**
     * Verify that a SingletonMap with a non‑null entry compared to a map that
     * contains the same key but maps it to {@code null} throws NPE.
     */
    @Test
    void equalsThrowsNullPointerExceptionWhenOtherMapHasNullValue() {
        // SingletonMap contains ("a", "1")
        SingletonMap<String, String> mapWithEntry = new SingletonMap<>("a", "1");
        // Other map contains ("a", null)
        Map<String, String> other = new HashMap<>();
        other.put("a", null);
        assertThrows(NullPointerException.class, () -> mapWithEntry.equals(other), "Calling equals when the other map returns null for the key should throw NPE");
    }

    /**
     * Verify that a SingletonMap with a {@code null} key and non‑null value
     * compared to a map that contains a {@code null} key mapping to {@code null}
     * throws NPE.
     */
    @Test
    void equalsThrowsNullPointerExceptionWhenOtherMapHasNullKeyAndNullValue() {
        // SingletonMap contains (null, "v")
        SingletonMap<String, String> mapWithNullKey = new SingletonMap<>(null, "v");
        // Other map contains (null, null)
        Map<String, String> other = new HashMap<>();
        other.put(null, null);
        assertThrows(NullPointerException.class, () -> mapWithNullKey.equals(other), "Calling equals when the other map returns null for a null key should throw NPE");
    }

    /**
     * Additional basic behavior: compare SingletonMap to a map with a single
     * entry that has a different value for the same key.
     */
    @Test
    void singletonMapNotEqualWhenSameKeyDifferentValue() {
        Map<String, Integer> other = new HashMap<>();
        // different value type/intentionally different
        other.put("k", 99);
        // The SingletonMap under test holds ("k","v") (String values)
        // The equals method will see size match (1) and key present,
        // then attempt to call other.get("k").equals("v") which returns false.
        assertFalse(singletonMap.equals(other), "Maps with same key but different values must not be equal");
    }

    /**
     * Verify that an empty SingletonMap is equal to another empty map
     * created via {@link java.util.HashMap}.
     */
    @Test
    void emptyMapEqualsEmptyHashMap() {
        Map<String, String> emptyHashMap = new HashMap<>();
        assertTrue(emptyMap.equals(emptyHashMap), "Empty SingletonMap should equal an empty HashMap");
        assertTrue(emptyHashMap.equals(emptyMap), "Empty HashMap should equal an empty SingletonMap");
    }
}
