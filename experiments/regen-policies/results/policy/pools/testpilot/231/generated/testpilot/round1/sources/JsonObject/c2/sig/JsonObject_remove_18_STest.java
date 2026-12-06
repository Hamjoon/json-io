package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_remove_18_STest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject with several entries, including a null key
        JsonObject json = new JsonObject();
        json.put("alpha", 42);
        json.put("beta", "value");
        json.put(null, "nullKeyValue");

        // Act & Assert: remove an existing key and verify the returned value and state
        Object removedAlpha = json.remove("alpha");
        assertEquals("Removed value for key \"alpha\" should be the original value", 42, removedAlpha);
        assertFalse("Key \"alpha\" should no longer be present after removal", json.containsKey("alpha"));
        assertEquals("Size should decrease by one after removing an existing key", 2, json.size());

        // Act & Assert: attempt to remove a non‑existent key; should return null and not affect size
        Object removedGamma = json.remove("gamma");
        assertNull("Removing a non‑existent key should return null", removedGamma);
        assertEquals("Size should remain unchanged after attempting to remove a missing key", 2, json.size());

        // Act & Assert: remove the entry with a null key
        Object removedNullKey = json.remove(null);
        assertEquals("Removed value for null key should be the original value", "nullKeyValue", removedNullKey);
        assertFalse("Null key should no longer be present after removal", json.containsKey(null));
        assertEquals("Size should decrease by one after removing the null key", 1, json.size());

        // Final sanity check: the remaining entry should be the one we added earlier ("beta")
        assertTrue("Remaining key should be \"beta\"", json.containsKey("beta"));
        assertEquals("Remaining value for key \"beta\" should be unchanged", "value", json.get("beta"));
    }
}
