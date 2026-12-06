package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SingletonMap_entrySet_Test {

    private SingletonMap<String, String> emptyMap;

    private SingletonMap<String, String> singletonMap;

    @BeforeEach
    void setupBeforeEach() {
        emptyMap = new SingletonMap<>();
        singletonMap = new SingletonMap<>("k", "v");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        emptyMap = null;
        singletonMap = null;
    }

    @Test
    void entrySetIsEmptyWhenMapIsUninitialized() {
        Set<Map.Entry<String, String>> entries = emptyMap.entrySet();
        assertTrue(entries.isEmpty(), "entrySet should be empty for an uninitialized map");
        assertEquals(0, entries.size(), "Size of entrySet should be 0 for an empty map");
    }

    @Test
    void entrySetContainsSingleEntryWhenMapIsInitialized() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        assertFalse(entries.isEmpty(), "entrySet should not be empty for an initialized map");
        assertEquals(1, entries.size(), "entrySet should contain exactly one element");
        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals("k", entry.getKey(), "Entry key should match the map key");
        assertEquals("v", entry.getValue(), "Entry value should match the map value");
    }

    @Test
    void entrySetEntrySetValueUpdatesUnderlyingMap() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        Map.Entry<String, String> entry = entries.iterator().next();
        // setValue should return the previous value
        String old = entry.setValue("newV");
        assertEquals("v", old, "setValue should return the previous value");
        // The map must reflect the new value
        assertEquals("newV", singletonMap.get("k"), "Map should reflect the updated value");
        // The entry view should also reflect the new value
        assertEquals("newV", entry.getValue(), "Entry view should reflect the updated value");
    }

    @Test
    void entrySetIsUnmodifiable() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        // The set returned by Collections.singleton is immutable.
        assertThrows(UnsupportedOperationException.class, () -> entries.add(new AbstractMap.SimpleEntry<>("x", "y")), "Adding to entrySet should throw UnsupportedOperationException");
    }

    @Test
    void entrySetAfterClearReturnsEmptyImmutableSet() {
        // Ensure the map is initialized first
        singletonMap.put("any", "value");
        singletonMap.clear();
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        assertTrue(entries.isEmpty(), "entrySet should be empty after clear()");
        assertEquals(0, entries.size(), "Size should be 0 after clear()");
        // Immutability check
        assertThrows(UnsupportedOperationException.class, () -> entries.add(new AbstractMap.SimpleEntry<>("x", "y")), "Adding to entrySet after clear should throw UnsupportedOperationException");
    }

    @Test
    void entrySetAfterRemoveReturnsEmptyImmutableSet() {
        singletonMap.put("k", "v");
        singletonMap.remove("k");
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        assertTrue(entries.isEmpty(), "entrySet should be empty after remove()");
        assertEquals(0, entries.size(), "Size should be 0 after remove()");
        assertThrows(UnsupportedOperationException.class, () -> entries.add(new AbstractMap.SimpleEntry<>("x", "y")), "Adding to entrySet after remove should throw UnsupportedOperationException");
    }

    @Test
    void entrySetAfterSecondPutReplacesPreviousKeyAndValue() {
        // First put (already done by constructor)
        // second put replaces internal key/value
        singletonMap.put("newKey", "newValue");
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        assertEquals(1, entries.size(), "entrySet should still contain exactly one entry");
        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals("newKey", entry.getKey(), "Key should be replaced by the second put");
        assertEquals("newValue", entry.getValue(), "Value should be replaced by the second put");
    }

    @Test
    void entrySetAcceptsNullKeyAndNullValue() {
        SingletonMap<String, String> mapWithNulls = new SingletonMap<>();
        mapWithNulls.put(null, null);
        Set<Map.Entry<String, String>> entries = mapWithNulls.entrySet();
        assertEquals(1, entries.size(), "Singleton set should contain one entry for null key/value");
        Map.Entry<String, String> entry = entries.iterator().next();
        assertNull(entry.getKey(), "Entry key should be null");
        assertNull(entry.getValue(), "Entry value should be null");
    }

    @Test
    void iteratorRemoveThrowsUnsupportedOperationException() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        Iterator<Map.Entry<String, String>> it = entries.iterator();
        assertTrue(it.hasNext(), "Iterator should have one element");
        // consume the sole element
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException for immutable set");
    }

    @Test
    void entrySetContainsEqualEntry() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        Map.Entry<String, String> equalEntry = new AbstractMap.SimpleEntry<>("k", "v");
        assertTrue(entries.contains(equalEntry), "A newly created entry with same key/value should be reported as contained");
    }

    @Test
    void entrySetToArrayContentMatchesStoredEntry() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        Object[] array = entries.toArray();
        assertEquals(1, array.length, "toArray() should return an array of length 1");
        assertTrue(array[0] instanceof Map.Entry, "Array element should be a Map.Entry");
        @SuppressWarnings("unchecked")
        Map.Entry<String, String> entry = (Map.Entry<String, String>) array[0];
        assertEquals("k", entry.getKey(), "Entry key from toArray should match");
        assertEquals("v", entry.getValue(), "Entry value from toArray should match");
    }

    @Test
    void entrySetHashCodeEqualsEntryHashCode() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals(entry.hashCode(), entries.hashCode(), "Hash code of singleton set should equal hash code of its sole entry");
    }

    @Test
    void entrySetIsEmptyAfterPutReturnsFalse() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        assertFalse(entries.isEmpty(), "After a successful put, entrySet().isEmpty() must be false");
    }

    @Test
    void iteratorNextAfterEndThrowsNoSuchElementException() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        Iterator<Map.Entry<String, String>> it = entries.iterator();
        // First call returns the entry
        assertTrue(it.hasNext());
        it.next();
        // Second call should throw
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling iterator.next() after the last element must throw NoSuchElementException");
    }

    @Test
    void entrySetAddAllThrowsUnsupportedOperationException() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        List<Map.Entry<String, String>> list = Collections.singletonList(new AbstractMap.SimpleEntry<>("a", "b"));
        assertThrows(UnsupportedOperationException.class, () -> entries.addAll(list), "addAll() must throw UnsupportedOperationException for immutable entrySet");
    }

    @Test
    void entrySetRemoveAllThrowsUnsupportedOperationException() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        List<Map.Entry<String, String>> list = Collections.singletonList(new AbstractMap.SimpleEntry<>("k", "v"));
        assertThrows(UnsupportedOperationException.class, () -> entries.removeAll(list), "removeAll() must throw UnsupportedOperationException for immutable entrySet");
    }

    @Test
    void entrySetRetainAllThrowsUnsupportedOperationException() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        List<Map.Entry<String, String>> list = Collections.singletonList(new AbstractMap.SimpleEntry<>("k", "v"));
        assertThrows(UnsupportedOperationException.class, () -> entries.retainAll(list), "retainAll() must throw UnsupportedOperationException for immutable entrySet");
    }

    @Test
    void entrySetClearThrowsUnsupportedOperationException() {
        Set<Map.Entry<String, String>> entries = singletonMap.entrySet();
        assertThrows(UnsupportedOperationException.class, entries::clear, "clear() must throw UnsupportedOperationException for immutable entrySet");
    }
}
