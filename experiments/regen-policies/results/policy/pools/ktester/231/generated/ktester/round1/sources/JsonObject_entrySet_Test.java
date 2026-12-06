package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;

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

    /**
     * When {@code keys} and {@code items} are set, {@code entrySet()} must build
     * a set of {@link Map.Entry} objects that delegate to those arrays.
     */
    @Test
    void entrySet_usesKeysAndItemsArrays() {
        // Arrange
        Object[] keys = new Object[] { "first", "second", "third" };
        Object[] items = new Object[] { 10, 20, 30 };
        jsonObject.setKeys(keys);
        jsonObject.setItems(items);
        // Act
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        // Assert size
        assertEquals(3, entrySet.size(), "Entry set size should match number of keys");
        // Verify each entry reflects the underlying arrays
        Map<Object, Object> asMap = new HashMap<>();
        for (Map.Entry<Object, Object> e : entrySet) {
            asMap.put(e.getKey(), e.getValue());
        }
        assertEquals(10, asMap.get("first"));
        assertEquals(20, asMap.get("second"));
        assertEquals(30, asMap.get("third"));
        // Modify a value through the entry and ensure the underlying array changes
        Map.Entry<Object, Object> firstEntry = entrySet.stream().filter(e -> "first".equals(e.getKey())).findFirst().orElseThrow(() -> new AssertionError("Missing entry for key 'first'"));
        Object old = firstEntry.setValue(99);
        assertEquals(10, old, "setValue should return the previous value");
        assertEquals(99, items[0], "Underlying items array must be updated");
        // The entry set should now reflect the new value
        assertEquals(99, jsonObject.entrySet().stream().filter(e -> "first".equals(e.getKey())).findFirst().get().getValue());
    }

    /**
     * When no {@code keys} / {@code items} arrays are present, the method must
     * delegate to the internal {@code jsonStore} map.
     */
    @Test
    void entrySet_usesJsonStoreWhenNoArrays() {
        // Arrange – populate the map via the public API
        jsonObject.put("alpha", "A");
        jsonObject.put("beta", "B");
        // Act
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        // Assert that the set contains the expected entries
        assertEquals(2, entrySet.size(), "Entry set size should match number of map entries");
        Map<Object, Object> asMap = new HashMap<>();
        for (Map.Entry<Object, Object> e : entrySet) {
            asMap.put(e.getKey(), e.getValue());
        }
        assertEquals("A", asMap.get("alpha"));
        assertEquals("B", asMap.get("beta"));
        // Modify a value through an entry and verify the change is reflected in the JsonObject
        Map.Entry<Object, Object> betaEntry = entrySet.stream().filter(e -> "beta".equals(e.getKey())).findFirst().orElseThrow(() -> new AssertionError("Missing entry for key 'beta'"));
        betaEntry.setValue("B-modified");
        assertEquals("B-modified", jsonObject.get("beta"));
    }

    /**
     * Verify that {@code equals} and {@code hashCode} of the generated entries
     * behave like standard map entries.
     */
    @Test
    void entrySet_generatedEntryEqualsAndHashCode() {
        // Arrange
        Object[] keys = new Object[] { "k1" };
        Object[] items = new Object[] { "v1" };
        jsonObject.setKeys(keys);
        jsonObject.setItems(items);
        // Act
        Map.Entry<Object, Object> entry = jsonObject.entrySet().iterator().next();
        // Assert equality with a regular map entry having same key/value
        Map.Entry<Object, Object> reference = Map.entry("k1", "v1");
        assertTrue(entry.equals(reference), "Generated entry should be equal to a standard entry with same key/value");
        assertEquals(entry.hashCode(), reference.hashCode(), "Hash codes should be identical");
    }

    /**
     * keysAndItemsPresent – case: two elements, verify size and contents.
     */
    @Test
    void keysAndItemsPresent_twoElements() {
        // Arrange
        Object[] keys = new Object[] { "a", "b" };
        Object[] items = new Object[] { 1, 2 };
        jsonObject.setKeys(keys);
        jsonObject.setItems(items);
        // Act
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        // Assert
        assertEquals(2, entrySet.size(), "Entry set should contain two entries");
        Map<Object, Object> map = new HashMap<>();
        entrySet.forEach(e -> map.put(e.getKey(), e.getValue()));
        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));
    }

    /**
     * keysAndItemsPresent – after setValue the underlying array is updated
     * and the cached hash becomes {@code null}.
     */
    @Test
    void keysAndItemsPresent_setValueResetsHash() throws Exception {
        // Arrange
        Object[] keys = new Object[] { "a", "b" };
        Object[] items = new Object[] { 1, 2 };
        jsonObject.setKeys(keys);
        jsonObject.setItems(items);
        // Force a hash to be cached (by calling hashCode once)
        jsonObject.hashCode();
        // Act
        Map.Entry<Object, Object> first = jsonObject.entrySet().stream().filter(e -> "a".equals(e.getKey())).findFirst().orElseThrow(() -> new AssertionError("Missing entry for key 'a'"));
        Object old = first.setValue(99);
        assertEquals(1, old, "setValue must return the previous value");
        // Assert that the underlying array changed
        assertEquals(99, items[0], "Underlying items array must reflect new value");
        // Verify that the cached hash field was cleared
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertNull(hashField.get(jsonObject), "hash field should be null after setValue");
    }

    /**
     * keysAndItemsPresent – empty arrays should produce an empty set.
     */
    @Test
    void keysAndItemsPresent_emptyArrays() {
        jsonObject.setKeys(new Object[0]);
        jsonObject.setItems(new Object[0]);
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        assertTrue(entrySet.isEmpty(), "Entry set must be empty when keys/items are empty arrays");
    }

    /**
     * jsonStoreFallback – empty jsonStore returns an empty set.
     */
    @Test
    void jsonStoreFallback_emptyStore() {
        // No entries added, keys/items remain null
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        assertTrue(entrySet.isEmpty(), "Entry set should be empty when jsonStore is empty");
    }

    /**
     * jsonStoreFallback – two entries added via {@code put} preserve insertion order.
     */
    @Test
    void jsonStoreFallback_twoEntriesPreserveOrder() {
        jsonObject.put("x", 10);
        jsonObject.put("y", 20);
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        assertEquals(2, entrySet.size(), "Entry set size must be 2");
        Iterator<Map.Entry<Object, Object>> it = entrySet.iterator();
        Map.Entry<Object, Object> first = it.next();
        assertEquals("x", first.getKey());
        assertEquals(10, first.getValue());
        Map.Entry<Object, Object> second = it.next();
        assertEquals("y", second.getKey());
        assertEquals(20, second.getValue());
    }

    /**
     * mismatchedArrayLengths – keys longer than items causes {@code ArrayIndexOutOfBoundsException}
     * when accessing the second entry's value.
     */
    @Test
    void mismatchedArrayLengths_getValueThrows() {
        jsonObject.setKeys(new Object[] { "a", "b" });
        // shorter
        jsonObject.setItems(new Object[] { 1 });
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        assertEquals(2, entrySet.size(), "Entry set should be built from keys length");
        // Get the second entry (index 1)
        List<Map.Entry<Object, Object>> list = new ArrayList<>(entrySet);
        Map.Entry<Object, Object> second = list.get(1);
        assertThrows(ArrayIndexOutOfBoundsException.class, second::getValue, "Accessing getValue on mismatched array should throw");
    }

    /**
     * mismatchedArrayLengths – setValue on the second entry throws {@code ArrayIndexOutOfBoundsException}.
     */
    @Test
    void mismatchedArrayLengths_setValueThrows() {
        jsonObject.setKeys(new Object[] { "a", "b" });
        // shorter
        jsonObject.setItems(new Object[] { 1 });
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        List<Map.Entry<Object, Object>> list = new ArrayList<>(entrySet);
        Map.Entry<Object, Object> second = list.get(1);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> second.setValue(99), "setValue on mismatched array should throw");
    }

    /**
     * keyHashCodeThrows – a key whose {@code hashCode()} throws propagates the exception.
     */
    @Test
    void keyHashCodeThrows_propagatesException() {
        // key whose hashCode throws
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("bad key hash");
            }

            @Override
            public boolean equals(Object obj) {
                return true;
            }
        };
        jsonObject.setKeys(new Object[] { badKey });
        jsonObject.setItems(new Object[] { "value" });
        Map.Entry<Object, Object> entry = jsonObject.entrySet().iterator().next();
        RuntimeException ex = assertThrows(RuntimeException.class, entry::hashCode, "Calling hashCode on entry should propagate key.hashCode() exception");
        assertEquals("bad key hash", ex.getMessage());
    }

    /**
     * valueHashCodeThrows – a value whose {@code hashCode()} throws propagates the exception.
     */
    @Test
    void valueHashCodeThrows_propagatesException() {
        // value whose hashCode throws
        Object badValue = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("bad value hash");
            }

            @Override
            public boolean equals(Object obj) {
                return true;
            }
        };
        jsonObject.setKeys(new Object[] { "k" });
        jsonObject.setItems(new Object[] { badValue });
        Map.Entry<Object, Object> entry = jsonObject.entrySet().iterator().next();
        RuntimeException ex = assertThrows(RuntimeException.class, entry::hashCode, "Calling hashCode on entry should propagate value.hashCode() exception");
        assertEquals("bad value hash", ex.getMessage());
    }

    /**
     * entryEqualsThrows – a key whose {@code equals()} throws causes {@code entry.equals(...)} to throw.
     */
    @Test
    void entryEqualsThrows_propagatesException() {
        // key whose equals throws
        Object badKey = new Object() {

            @Override
            public boolean equals(Object obj) {
                throw new RuntimeException("bad key equals");
            }

            @Override
            public int hashCode() {
                return 1;
            }
        };
        jsonObject.setKeys(new Object[] { badKey });
        jsonObject.setItems(new Object[] { "v" });
        Map.Entry<Object, Object> entry = jsonObject.entrySet().iterator().next();
        Map.Entry<Object, Object> other = new AbstractMap.SimpleEntry<>(badKey, "v");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> entry.equals(other), "entry.equals should propagate key.equals() exception");
        assertEquals("bad key equals", ex.getMessage());
    }
}
