package com.cedarsoftware.io.util;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class SingletonMapEntrySetTest {

    /* --------------------------------------------------------------
     *  Test data providers
     * -------------------------------------------------------------- */
    private static Stream<Arguments> provideSetsForImmutability() {
        // Empty set case
        SingletonMap<String, Integer> emptyMap = new SingletonMap<>();
        Set<Map.Entry<String, Integer>> emptySet = emptyMap.entrySet();

        // Singleton set case
        SingletonMap<String, Integer> singletonMap = new SingletonMap<>("X", 1);
        Set<Map.Entry<String, Integer>> singletonSet = singletonMap.entrySet();

        return Stream.of(
                Arguments.of("Empty entrySet immutability", emptySet),
                Arguments.of("Singleton entrySet immutability", singletonSet)
        );
    }

    @Test
    void entrySetReturnsEmptyWhenMapIsUninitialized() {
        // Given: a freshly created SingletonMap with no key/value supplied
        SingletonMap<String, String> map = new SingletonMap<>();

        // When: entrySet() is called
        Set<Map.Entry<String, String>> entries = map.entrySet();

        // Then: the set must be empty and immutable
        assertNotNull(entries, "entrySet should never be null");
        assertTrue(entries.isEmpty(), "entrySet should be empty for an uninitialized map");

        // Attempt to modify the set – should throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> entries.add(null),
                "Adding to the empty entrySet must throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, entries::clear,
                "Clearing the empty entrySet must throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, () -> entries.remove(null),
                "Removing from the empty entrySet must throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, () -> entries.addAll(Collections.emptyList()),
                "addAll on the empty entrySet must throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, () -> entries.removeAll(Collections.emptyList()),
                "removeAll on the empty entrySet must throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, () -> entries.retainAll(Collections.emptyList()),
                "retainAll on the empty entrySet must throw UnsupportedOperationException");
    }

    @Test
    void entrySetReturnsSingletonWhenMapIsInitialized() {
        // Given: a SingletonMap constructed with a key/value pair
        String key = "myKey";
        String value = "myValue";
        SingletonMap<String, String> map = new SingletonMap<>(key, value);

        // When: entrySet() is called
        Set<Map.Entry<String, String>> entries = map.entrySet();

        // Then: the set must contain exactly one entry with the supplied key/value
        assertNotNull(entries, "entrySet should never be null");
        assertEquals(1, entries.size(), "entrySet should contain exactly one entry");
        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals(key, entry.getKey(), "Entry key should match the map's key");
        assertEquals(value, entry.getValue(), "Entry value should match the map's value");

        // The set itself must be immutable with respect to structural changes
        assertAll("Immutable set operations",
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.add(null)),
                () -> assertThrows(UnsupportedOperationException.class, entries::clear),
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.remove(null)),
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.addAll(Collections.emptyList())),
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.removeAll(Collections.emptyList())),
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.retainAll(Collections.emptyList()))
        );
    }

    @Test
    void iteratorOnEmptyEntrySetThrowsCorrectExceptions() {
        SingletonMap<String, String> map = new SingletonMap<>();
        Set<Map.Entry<String, String>> entries = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entries.iterator();

        // next() on empty iterator → NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next,
                "Calling next() on an empty iterator should throw NoSuchElementException");

        // remove() without a preceding next() → IllegalStateException
        assertThrows(IllegalStateException.class, it::remove,
                "Calling remove() without next() should throw IllegalStateException");
    }

    @Test
    void entrySetEntrySetValueUpdatesMap() {
        // Given: an initialized map
        SingletonMap<String, Integer> map = new SingletonMap<>("A", 10);
        Map.Entry<String, Integer> entry = map.entrySet().iterator().next();

        // When: setValue is used
        Integer oldValue = entry.setValue(20);

        // Then: old value is returned and both entry and map reflect the new value
        assertEquals(10, oldValue, "setValue should return the previous value");
        assertEquals(20, entry.getValue(), "Entry should now hold the new value");
        assertEquals(20, map.get("A"), "Map should reflect the updated value");
    }

    @Test
    void singletonSetStructuralModificationAttemptsThrow() {
        SingletonMap<String, Integer> map = new SingletonMap<>("B", 5);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        // All structural modification attempts must fail
        assertAll("Singleton set immutability",
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.add(null)),
                () -> assertThrows(UnsupportedOperationException.class, entries::clear),
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.remove(null)),
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.addAll(Collections.emptyList())),
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.removeAll(Collections.emptyList())),
                () -> assertThrows(UnsupportedOperationException.class, () -> entries.retainAll(Collections.emptyList()))
        );
    }

    /* --------------------------------------------------------------
     *  Null key/value handling
     * -------------------------------------------------------------- */
    @Test
    void entrySetHandlesNullKeyAndValue() {
        // Given: map with null key and null value
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, null);

        // When: entrySet() is retrieved
        Set<Map.Entry<String, String>> entries = map.entrySet();

        // Then: set contains a single entry with null key/value
        assertEquals(1, entries.size(), "Entry set should contain one element");
        Map.Entry<String, String> entry = entries.iterator().next();
        assertNull(entry.getKey(), "Entry key should be null");
        assertNull(entry.getValue(), "Entry value should be null");
        assertNull(map.get(null), "Map.get(null) should return null");
    }

    @Test
    void entrySetNullValueCanBeReplaced() {
        // Given: map with null key/value
        SingletonMap<String, String> map = new SingletonMap<>();
        map.put(null, null);
        Map.Entry<String, String> entry = map.entrySet().iterator().next();

        // When: setValue is called with a non‑null value
        String old = entry.setValue("value");

        // Then: old value is null and map reflects the new value
        assertNull(old, "Old value should be null");
        assertEquals("value", entry.getValue(), "Entry should now hold the new value");
        assertEquals("value", map.get(null), "Map.get(null) should return the new value");
    }

    /* --------------------------------------------------------------
     *  Immutable set – structural modification attempts (both empty & singleton)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} – {0}")
    @MethodSource("provideSetsForImmutability")
    void immutableSetStructuralModificationsThrow(String description, Set<Map.Entry<String, Integer>> set) {
        assertAll(description,
                () -> assertThrows(UnsupportedOperationException.class, () -> set.add(null), "add should throw UnsupportedOperationException"),
                () -> assertThrows(UnsupportedOperationException.class, set::clear, "clear should throw UnsupportedOperationException"),
                () -> assertThrows(UnsupportedOperationException.class, () -> set.remove(null), "remove should throw UnsupportedOperationException"),
                () -> assertThrows(UnsupportedOperationException.class, () -> set.addAll(Collections.emptyList()), "addAll should throw UnsupportedOperationException"),
                () -> assertThrows(UnsupportedOperationException.class, () -> set.removeAll(Collections.emptyList()), "removeAll should throw UnsupportedOperationException"),
                () -> assertThrows(UnsupportedOperationException.class, () -> set.retainAll(Collections.emptyList()), "retainAll should throw UnsupportedOperationException")
        );
    }
}