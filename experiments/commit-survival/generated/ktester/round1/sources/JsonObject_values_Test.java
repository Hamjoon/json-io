package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_values_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @Test
    void values_isEmpty_onNewInstance() {
        Collection<Object> values = jsonObject.values();
        assertTrue(values.isEmpty(), "Values collection should be empty for a newly created JsonObject");
        assertEquals(0, jsonObject.size(), "Map size should be 0 for a newly created JsonObject");
    }

    @Test
    void values_containsAllPutValues_inInsertionOrder() {
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);
        jsonObject.put("third", 3);
        Collection<Object> values = jsonObject.values();
        assertEquals(3, values.size(), "Values collection size should match number of entries");
        Iterator<Object> it = values.iterator();
        // LinkedHashMap preserves insertion order, so the collection should as well.
        assertEquals(1, it.next(), "First value should be 1");
        assertEquals(2, it.next(), "Second value should be 2");
        assertEquals(3, it.next(), "Third value should be 3");
    }

    @Test
    void values_isBackedByMap_removeViaCollectionReflectsInMap() {
        jsonObject.put("a", "alpha");
        jsonObject.put("b", "beta");
        jsonObject.put("c", "gamma");
        Collection<Object> values = jsonObject.values();
        // Remove "beta" via the collection iterator
        Iterator<Object> it = values.iterator();
        while (it.hasNext()) {
            if ("beta".equals(it.next())) {
                it.remove();
                break;
            }
        }
        // The map should no longer contain the key "b"
        assertFalse(jsonObject.containsKey("b"), "Key 'b' should have been removed from the map");
        assertEquals(2, jsonObject.size(), "Map size should be reduced after removal via values collection");
        assertFalse(values.contains("beta"), "Values collection should no longer contain the removed value");
    }

    @Test
    void values_isBackedByMap_putAfterObtainingCollectionIsVisible() {
        jsonObject.put("x", 10);
        Collection<Object> values = jsonObject.values();
        // Add a new entry after we already have the collection view
        jsonObject.put("y", 20);
        assertEquals(2, values.size(), "Values collection should reflect the new entry added to the map");
        assertTrue(values.contains(20), "Values collection should contain the newly added value 20");
    }

    @Test
    void values_modificationsDoNotThrowUnsupportedOperationException() {
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        Collection<Object> values = jsonObject.values();
        // The collection returned by a LinkedHashMap is mutable; ensure remove works without exception.
        assertDoesNotThrow(() -> values.remove("v1"), "Removing an element from the values collection should not throw");
        assertFalse(jsonObject.containsKey("k1"), "Corresponding key should be removed from the map after removal via values");
    }

    @Test
    void values_reflectsAdditionAfterCollectionObtained() {
        // Populate initial entries
        jsonObject.put("k1", "alpha");
        jsonObject.put("k2", 42);
        jsonObject.put("k3", true);
        Collection<Object> values = jsonObject.values();
        // Add a fourth entry after collection retrieval
        jsonObject.put("k4", "new");
        List<Object> expected = List.of("alpha", 42, true, "new");
        assertEquals(expected, new ArrayList<>(values), "Values collection should reflect added entry in insertion order");
    }

    @Test
    void values_iteratorRemoveFirstElementUpdatesMap() {
        jsonObject.put("k1", "alpha");
        jsonObject.put("k2", 42);
        jsonObject.put("k3", true);
        Collection<Object> values = jsonObject.values();
        Iterator<Object> it = values.iterator();
        // Remove first element ("alpha")
        assertEquals("alpha", it.next());
        it.remove();
        assertFalse(jsonObject.containsKey("k1"), "Key 'k1' should be removed after iterator.remove()");
        assertEquals(List.of(42, true), new ArrayList<>(jsonObject.values()));
    }

    @Test
    void values_clearedAndRepopulatedShowsOnlyNewEntries() {
        jsonObject.clear();
        jsonObject.put("x", "beta");
        jsonObject.put("y", 99);
        Collection<Object> values = jsonObject.values();
        List<Object> expected = List.of("beta", 99);
        assertEquals(expected, new ArrayList<>(values));
    }

    @Test
    void values_liveAfterRemoveKeyDirectly() {
        jsonObject.put("k1", "alpha");
        jsonObject.put("k2", 42);
        jsonObject.put("k3", true);
        Collection<Object> values = jsonObject.values();
        // Direct removal via map API
        jsonObject.remove("k2");
        assertFalse(values.contains(42), "Values collection should no longer contain value removed via map");
        assertEquals(2, values.size());
    }

    @Test
    void values_containsNullValue() {
        jsonObject.put("nKey", null);
        Collection<Object> values = jsonObject.values();
        assertEquals(1, values.size());
        assertTrue(values.contains(null), "Values collection should contain a null element");
    }

    @Test
    void values_containsValueForNullKey() {
        jsonObject.put(null, "nullKeyValue");
        Collection<Object> values = jsonObject.values();
        assertEquals(1, values.size());
        assertTrue(values.contains("nullKeyValue"), "Values collection should contain value associated with null key");
    }

    @Test
    void values_addOperationIsUnsupported() {
        jsonObject.put("a", 1);
        Collection<Object> values = jsonObject.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add("extra"), "Calling add on values() collection must throw UnsupportedOperationException");
    }

    @Test
    void values_putAllPreservesInsertionOrder() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("k1", "a");
        map.put("k2", "b");
        map.put("k3", "c");
        jsonObject.putAll(map);
        Collection<Object> values = jsonObject.values();
        List<Object> expected = List.of("a", "b", "c");
        assertEquals(expected, new ArrayList<>(values));
    }

    @Test
    void values_duplicateKeyKeepsLatestValueOnly() {
        jsonObject.put("dup", "first");
        // overwrite
        jsonObject.put("dup", "second");
        Collection<Object> values = jsonObject.values();
        assertEquals(1, values.size());
        assertTrue(values.contains("second"));
        assertFalse(values.contains("first"));
    }

    @Test
    void values_removeNonExistentKeyDoesNotAffectCollection() {
        jsonObject.put("k1", "v1");
        Collection<Object> values = jsonObject.values();
        jsonObject.remove("nonexistent");
        assertEquals(1, values.size());
        assertTrue(values.contains("v1"));
    }

    @Test
    void values_clearAfterCollectionObtainedEmptiesCollection() {
        jsonObject.put("a", "alpha");
        jsonObject.put("b", "beta");
        Collection<Object> values = jsonObject.values();
        jsonObject.clear();
        assertTrue(values.isEmpty(), "Collection view should be empty after clear() on the map");
    }

    @Test
    void values_iteratorRemoveAfterMultipleNextCalls() {
        jsonObject.put("k1", "alpha");
        jsonObject.put("k2", "beta");
        jsonObject.put("k3", "gamma");
        Collection<Object> values = jsonObject.values();
        Iterator<Object> it = values.iterator();
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        // should remove "beta"
        it.remove();
        assertFalse(jsonObject.containsKey("k2"));
        assertEquals(List.of("alpha", "gamma"), new ArrayList<>(jsonObject.values()));
    }

    @Test
    void values_containsReturnsTrueForExistingValue() {
        jsonObject.put("k", "beta");
        Collection<Object> values = jsonObject.values();
        assertTrue(values.contains("beta"));
    }

    @Test
    void values_toArrayPreservesInsertionOrder() {
        jsonObject.put("k1", "alpha");
        jsonObject.put("k2", "beta");
        Collection<Object> values = jsonObject.values();
        Object[] array = values.toArray();
        assertArrayEquals(new Object[] { "alpha", "beta" }, array);
    }

    @Test
    void values_iteratorRemoveBeforeNextThrowsIllegalStateException() {
        jsonObject.put("k", "v");
        Collection<Object> values = jsonObject.values();
        Iterator<Object> it = values.iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling iterator.remove() before next() must throw IllegalStateException");
    }

    @Test
    void values_iteratorRemoveTwiceConsecutivelyThrowsIllegalStateException() {
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        Collection<Object> values = jsonObject.values();
        Iterator<Object> it = values.iterator();
        assertEquals("v1", it.next());
        // first removal OK
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second consecutive remove() without next() must throw IllegalStateException");
    }

    @Test
    void values_iteratorDetectsConcurrentModification() {
        jsonObject.put("k1", "v1");
        Collection<Object> values = jsonObject.values();
        Iterator<Object> it = values.iterator();
        // Structural change after iterator creation
        jsonObject.put("k2", "v2");
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should throw ConcurrentModificationException after map modification");
    }

    @Test
    void values_addAllIsUnsupported() {
        jsonObject.put("k", "v");
        Collection<Object> values = jsonObject.values();
        assertThrows(UnsupportedOperationException.class, () -> values.addAll(Collections.singleton("extra")), "addAll on values() collection must throw UnsupportedOperationException");
    }

    @Test
    void values_retainAllIsUnsupported() {
        jsonObject.put("k", "v");
        Collection<Object> values = jsonObject.values();
        assertThrows(UnsupportedOperationException.class, () -> values.retainAll(Set.of("v")), "retainAll on values() collection must throw UnsupportedOperationException");
    }

    @Test
    void values_removeAllIsUnsupported() {
        jsonObject.put("k", "v");
        Collection<Object> values = jsonObject.values();
        assertThrows(UnsupportedOperationException.class, () -> values.removeAll(Set.of("v")), "removeAll on values() collection must throw UnsupportedOperationException");
    }

    @Test
    void values_toArrayWithNullArgumentThrowsNullPointerException() {
        jsonObject.put("k", "v");
        Collection<Object> values = jsonObject.values();
        // Cast null to Object[] to select the correct overload and trigger NPE as per contract.
        assertThrows(NullPointerException.class, () -> values.toArray((Object[]) null), "toArray(null) must throw NullPointerException");
    }

    @Test
    void values_removeAllWithNullArgumentThrowsNullPointerException() {
        jsonObject.put("k", "v");
        Collection<Object> values = jsonObject.values();
        assertThrows(NullPointerException.class, () -> values.removeAll(null), "removeAll(null) must throw NullPointerException");
    }

    @Test
    void values_retainAllWithNullArgumentThrowsNullPointerException() {
        jsonObject.put("k", "v");
        Collection<Object> values = jsonObject.values();
        assertThrows(NullPointerException.class, () -> values.retainAll(null), "retainAll(null) must throw NullPointerException");
    }
}
