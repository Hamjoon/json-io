package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class JsonObject_getKeys_Test {

    @Test
    void getKeys_returnsNullWhenNeverSet() {
        JsonObject jsonObject = new JsonObject();
        assertNull(jsonObject.getKeys(), "A newly created JsonObject should have a null keys array");
    }

    @Test
    void getKeys_returnsSameArrayThatWasSet() {
        JsonObject jsonObject = new JsonObject();
        Object[] keys = new Object[] { "first", "second", "third" };
        // setKeys is package‑private; the test class resides in the same package.
        jsonObject.setKeys(keys);
        Object[] retrieved = jsonObject.getKeys();
        assertSame(keys, retrieved, "getKeys() must return the exact same array instance that was set via setKeys()");
    }

    @Test
    void getKeys_reflectsMutationsOnReturnedArray() {
        JsonObject jsonObject = new JsonObject();
        Object[] original = new Object[] { "a", "b" };
        jsonObject.setKeys(original);
        // Retrieve and mutate the array.
        Object[] returned = jsonObject.getKeys();
        returned[0] = "changed";
        // Subsequent call should see the mutation because the same array instance is stored.
        Object[] afterMutation = jsonObject.getKeys();
        assertEquals("changed", afterMutation[0], "Mutating the array returned by getKeys() should affect the internal state");
    }

    @Test
    void getKeys_canBeReplacedWithAnotherArray() {
        JsonObject jsonObject = new JsonObject();
        Object[] first = new Object[] { 1, 2 };
        Object[] second = new Object[] { "x", "y", "z" };
        jsonObject.setKeys(first);
        assertArrayEquals(first, jsonObject.getKeys(), "First keys array should be stored correctly");
        jsonObject.setKeys(second);
        assertArrayEquals(second, jsonObject.getKeys(), "After resetting, the second keys array should be stored");
        assertNotSame(first, jsonObject.getKeys(), "The stored reference should now point to the second array, not the first");
    }

    @Test
    void getKeys_returnsEmptyArrayWhenSetToEmpty() {
        JsonObject jsonObject = new JsonObject();
        Object[] empty = new Object[0];
        jsonObject.setKeys(empty);
        Object[] retrieved = jsonObject.getKeys();
        assertNotNull(retrieved, "Empty array should not be converted to null");
        assertEquals(0, retrieved.length, "Retrieved array should have length zero");
        assertSame(empty, retrieved, "The empty array instance set should be the same instance returned");
    }

    @Test
    void getKeys_afterPutEntries_reflectsInsertionOrder() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);
        Object[] expected = new Object[] { "first", "second" };
        assertArrayEquals(expected, jsonObject.getKeys(), "Keys array must contain inserted keys in insertion order");
    }

    @Test
    void getKeys_afterClear_returnsNull() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("temp", 99);
        jsonObject.clear();
        assertNull(jsonObject.getKeys(), "After clear() the internal keys array should be reset to null");
    }

    @Test
    void getKeys_afterSetKeysNull_returnsNull() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setKeys(null);
        assertNull(jsonObject.getKeys(), "Calling setKeys(null) should result in getKeys() returning null");
    }

    @Test
    void getKeys_duplicateKeyHandling_keepsSingleInstance() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("dup", 1);
        // second put should replace the value, not add a new key
        jsonObject.put("dup", 2);
        Object[] expected = new Object[] { "dup" };
        assertArrayEquals(expected, jsonObject.getKeys(), "Duplicate keys must not appear twice in the keys array");
        assertEquals(1, jsonObject.size(), "Map size should reflect only one entry for the duplicate key");
    }

    @Test
    void getKeys_withNullKey_includesNullInArray() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put(null, "value");
        Object[] expected = new Object[] { null };
        assertArrayEquals(expected, jsonObject.getKeys(), "A null key must be represented as a null element in the keys array");
    }

    @Test
    void getKeys_afterPutAll_preservesLinkedHashMapOrder() {
        JsonObject jsonObject = new JsonObject();
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        jsonObject.putAll(source);
        Object[] expected = new Object[] { "a", "b", "c" };
        assertArrayEquals(expected, jsonObject.getKeys(), "putAll should preserve iteration order of the supplied LinkedHashMap");
    }

    @Test
    void getKeys_afterRemove_updatesArray() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("x", 10);
        jsonObject.put("y", 20);
        jsonObject.remove("x");
        Object[] expected = new Object[] { "y" };
        assertArrayEquals(expected, jsonObject.getKeys(), "After removing a key the keys array must contain only the remaining keys");
    }

    @Test
    void getKeys_afterClearThenPut_startsFreshArray() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("one", 1);
        jsonObject.clear();
        jsonObject.put("two", 2);
        Object[] expected = new Object[] { "two" };
        assertArrayEquals(expected, jsonObject.getKeys(), "After clear(), subsequent puts should repopulate the keys array from scratch");
    }

    @Test
    void getKeys_afterSetItemsOnly_staysNull() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[] { "val1", "val2" });
        assertNull(jsonObject.getKeys(), "Setting only the items (values) must not affect the keys array");
    }

    @Test
    void getKeys_arrayMutability_modifyReturnedArrayIsReflected() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setKeys(new Object[] { "k1", "k2" });
        Object[] returned = jsonObject.getKeys();
        returned[0] = "changed";
        Object[] after = jsonObject.getKeys();
        Object[] expected = new Object[] { "changed", "k2" };
        assertArrayEquals(expected, after, "Mutating the array returned by getKeys() must be reflected in subsequent calls");
    }
}
