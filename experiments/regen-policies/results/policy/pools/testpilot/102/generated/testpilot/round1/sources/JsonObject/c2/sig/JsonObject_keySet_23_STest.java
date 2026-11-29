package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

public class JsonObject_keySet_23_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a JsonObject and populate it with a variety of keys
        JsonObject jo = new JsonObject();
        jo.put("first", "value1");
        jo.put(2, "value2");
        jo.put(null, "nullKey");

        // Act: obtain the key set
        Set<Object> keys = jo.keySet();

        // Assert: the key set contains exactly the keys we added
        assertEquals("Key set size should match number of entries", 3, keys.size());
        assertTrue("Key set should contain the string key \"first\"", keys.contains("first"));
        assertTrue("Key set should contain the integer key 2", keys.contains(2));
        assertTrue("Key set should contain the null key", keys.contains(null));

        // The key set is a live view – removing a key from the set removes it from the JsonObject
        boolean removed = keys.remove(2);
        assertTrue("Removing key 2 via the key set should succeed", removed);
        assertFalse("JsonObject should no longer contain key 2 after removal", jo.containsKey(2));
        assertEquals("JsonObject size should reflect removal", 2, jo.size());

        // Adding a new entry to the JsonObject should be reflected in the key set
        jo.put("newKey", "newValue");
        assertTrue("Key set should reflect newly added key \"newKey\"", keys.contains("newKey"));
        assertEquals("Key set size should be updated after addition", 3, keys.size());
    }
}
