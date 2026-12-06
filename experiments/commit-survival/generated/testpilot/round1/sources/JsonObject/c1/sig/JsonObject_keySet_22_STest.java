package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class JsonObject_keySet_22_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a JsonObject and populate it with a few entries
        JsonObject json = new JsonObject();
        json.put("first", 1);
        json.put(2, "second");

        // Act: obtain the key set
        Set<Object> keys = json.keySet();

        // Assert: the key set reflects the current contents
        assertEquals("Key set should contain exactly two elements", 2, keys.size());
        assertTrue("Key set should contain the string key \"first\"", keys.contains("first"));
        assertTrue("Key set should contain the integer key 2", keys.contains(2));

        // Modify the key set and verify that the underlying JsonObject changes accordingly
        keys.remove("first");
        assertFalse("JsonObject should no longer contain the removed key", json.containsKey("first"));
        assertEquals("JsonObject size should shrink after removal via keySet", 1, json.size());

        // Add a new entry to the JsonObject and verify the key set updates automatically
        json.put("third", 3);
        assertTrue("Key set should reflect newly added key \"third\"", keys.contains("third"));
        assertEquals("Key set size should now be two after addition", 2, keys.size());
    }
}
