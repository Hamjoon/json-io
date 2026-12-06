package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonObject_put_19_SUTest {

    @Test
    public void testPut() {
        // Create a fresh JsonObject (behaves like a Map)
        JsonObject jsonObject = new JsonObject();

        // 1. Adding a new key should return null and store the value
        Object previous = jsonObject.put("firstKey", 123);
        assertNull("Putting a new key should return null", previous);
        assertEquals("Value should be stored under the new key", 123, jsonObject.get("firstKey"));
        assertEquals("Size should be 1 after first insertion", 1, jsonObject.size());

        // 2. Updating an existing key should return the old value and replace it
        previous = jsonObject.put("firstKey", "newValue");
        assertEquals("Putting an existing key should return the previous value", 123, previous);
        assertEquals("Value should be replaced with the new one", "newValue", jsonObject.get("firstKey"));
        assertEquals("Size should remain unchanged after update", 1, jsonObject.size());

        // 3. Adding a second distinct key
        previous = jsonObject.put("secondKey", null);
        assertNull("Putting a new key with null value should return null", previous);
        assertTrue("JsonObject should contain the second key", jsonObject.containsKey("secondKey"));
        assertNull("The stored value for the second key should be null", jsonObject.get("secondKey"));
        assertEquals("Size should be 2 after adding a second key", 2, jsonObject.size());

        // 4. Verify that the internal ordering (LinkedHashMap semantics) is preserved
        //    The iterator should return keys in insertion order: firstKey, secondKey
        java.util.Iterator<Object> keyIter = jsonObject.keySet().iterator();
        assertTrue("There should be at least one key", keyIter.hasNext());
        assertEquals("First key should be 'firstKey'", "firstKey", keyIter.next());
        assertTrue("There should be a second key", keyIter.hasNext());
        assertEquals("Second key should be 'secondKey'", "secondKey", keyIter.next());
        assertFalse("No more keys should remain", keyIter.hasNext());
    }
}
