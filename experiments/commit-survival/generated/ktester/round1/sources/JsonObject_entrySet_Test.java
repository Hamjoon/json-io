package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import java.util.AbstractMap;
import java.util.NoSuchElementException;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class JsonObject_entrySet_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    @Test
    void entrySetIsEmptyForNewObject() {
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        assertTrue(entrySet.isEmpty(), "Entry set should be empty for a newly created JsonObject");
    }

    @Test
    void entrySetReflectsSinglePut() {
        jsonObject.put("key1", "value1");
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        assertEquals(1, entrySet.size(), "Entry set size should be 1 after one put");
        Map.Entry<Object, Object> entry = entrySet.iterator().next();
        assertEquals("key1", entry.getKey(), "Key should match the inserted key");
        assertEquals("value1", entry.getValue(), "Value should match the inserted value");
    }

    @Test
    void entrySetPreservesInsertionOrder() {
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);
        jsonObject.put("third", 3);
        Iterator<Map.Entry<Object, Object>> iterator = jsonObject.entrySet().iterator();
        assertTrue(iterator.hasNext());
        Map.Entry<Object, Object> e1 = iterator.next();
        assertEquals("first", e1.getKey());
        assertTrue(iterator.hasNext());
        Map.Entry<Object, Object> e2 = iterator.next();
        assertEquals("second", e2.getKey());
        assertTrue(iterator.hasNext());
        Map.Entry<Object, Object> e3 = iterator.next();
        assertEquals("third", e3.getKey());
        assertFalse(iterator.hasNext());
    }

    @Test
    void entrySetIsLiveViewWhenRemovingViaIterator() {
        jsonObject.put("a", "A");
        jsonObject.put("b", "B");
        jsonObject.put("c", "C");
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        Iterator<Map.Entry<Object, Object>> iterator = entrySet.iterator();
        while (iterator.hasNext()) {
            Map.Entry<Object, Object> entry = iterator.next();
            if ("b".equals(entry.getKey())) {
                iterator.remove();
            }
        }
        assertNull(jsonObject.get("b"), "Key 'b' should have been removed via iterator");
        assertEquals(2, jsonObject.size(), "JsonObject should contain two entries after removal");
    }

    @Test
    void entrySetReflectsSubsequentPuts() {
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        jsonObject.put("newKey", "newValue");
        boolean found = entrySet.stream().anyMatch(e -> "newKey".equals(e.getKey()) && "newValue".equals(e.getValue()));
        assertTrue(found, "Entry set should reflect entries added after the set was obtained");
    }

    @Test
    void entrySetAddOperationIsUnsupported() {
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        Map.Entry<Object, Object> foreignEntry = new AbstractMap.SimpleEntry<>("k", "v");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(foreignEntry), "Adding an entry to the entrySet should throw UnsupportedOperationException");
    }

    @Test
    void entrySetEntryValueModificationUpdatesJsonObject() {
        jsonObject.put("mutableKey", "oldValue");
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        Map.Entry<Object, Object> entry = entrySet.iterator().next();
        // mutate the value via Map.Entry#setValue
        entry.setValue("newValue");
        assertEquals("newValue", jsonObject.get("mutableKey"), "Changing the entry's value should be reflected in the underlying JsonObject");
    }

    @Test
    void entrySetMultipleCallsReturnSameBackingSet() {
        Set<Map.Entry<Object, Object>> first = jsonObject.entrySet();
        Set<Map.Entry<Object, Object>> second = jsonObject.entrySet();
        // LinkedHashMap.entrySet() returns the same instance each call
        assertSame(first, second, "Multiple calls to entrySet() should return the same Set instance");
        // verify that modifications via one view are visible via the other
        jsonObject.put("x", 1);
        assertTrue(second.stream().anyMatch(e -> "x".equals(e.getKey())), "Changes made through the JsonObject should be visible through any previously obtained entrySet view");
    }

    @Test
    void entrySetHandlesNullKey() {
        jsonObject.put(null, "nullKeyValue");
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        assertEquals(1, entrySet.size(), "Entry set should contain one entry for the null key");
        Map.Entry<Object, Object> entry = entrySet.iterator().next();
        assertNull(entry.getKey(), "The entry's key should be null");
        assertEquals("nullKeyValue", entry.getValue(), "The entry's value should match the stored value");
        assertEquals("nullKeyValue", jsonObject.get(null), "JsonObject.get(null) should return the stored value");
    }

    @Test
    void entrySetHandlesNullValue() {
        jsonObject.put("nullValueKey", null);
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        assertEquals(1, entrySet.size(), "Entry set should contain one entry for the null value");
        Map.Entry<Object, Object> entry = entrySet.iterator().next();
        assertEquals("nullValueKey", entry.getKey(), "The entry's key should match the inserted key");
        assertNull(entry.getValue(), "The entry's value should be null");
        assertNull(jsonObject.get("nullValueKey"), "JsonObject.get(key) should return null for a null value");
    }

    @Test
    void entrySetIteratorNextOnEmptyThrowsNoSuchElementException() {
        Iterator<Map.Entry<Object, Object>> iterator = jsonObject.entrySet().iterator();
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an empty iterator should throw NoSuchElementException");
    }

    @Test
    void entrySetIteratorRemoveBeforeNextThrowsIllegalStateException() {
        jsonObject.put("a", 1);
        Iterator<Map.Entry<Object, Object>> iterator = jsonObject.entrySet().iterator();
        assertThrows(IllegalStateException.class, iterator::remove, "Calling remove() before next() should throw IllegalStateException");
    }

    @Test
    void entrySetIteratorDetectsConcurrentModification() {
        jsonObject.put("first", 1);
        Iterator<Map.Entry<Object, Object>> iterator = jsonObject.entrySet().iterator();
        // advance once – iterator is now positioned after the first element
        assertTrue(iterator.hasNext());
        iterator.next();
        // modify the underlying map after iterator creation
        jsonObject.put("second", 2);
        // any further iterator operation should detect the concurrent modification
        assertThrows(ConcurrentModificationException.class, iterator::next, "Iterator should throw ConcurrentModificationException after underlying map modification");
    }

    @Test
    void entrySetRemoveForeignEntryThrowsIllegalArgumentException() {
        // Create a foreign map and obtain one of its entries
        Map<String, String> foreignMap = new java.util.HashMap<>();
        foreignMap.put("foreignKey", "foreignValue");
        Map.Entry<String, String> foreignEntry = foreignMap.entrySet().iterator().next();
        // Attempt to remove the foreign entry from JsonObject's entrySet
        Set<Map.Entry<Object, Object>> jsonEntrySet = jsonObject.entrySet();
        assertThrows(IllegalArgumentException.class, () -> jsonEntrySet.remove(foreignEntry), "Removing an entry that does not belong to the JsonObject should throw IllegalArgumentException");
    }
}
