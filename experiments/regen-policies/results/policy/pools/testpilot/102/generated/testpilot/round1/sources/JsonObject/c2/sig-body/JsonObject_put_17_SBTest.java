package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_put_17_SBTest {

    @Test
    public void testPut() {
        // Create a fresh JsonObject (it behaves like a Map)
        JsonObject json = new JsonObject();

        // First insertion – no previous value should be returned
        Object previous = json.put("key1", "value1");
        assertNull("First put should return null because the key was absent", previous);
        assertEquals("value1", json.get("key1"));

        // Capture the hash code after the first insertion
        int hashAfterFirstPut = json.hashCode();

        // Second insertion with the same key – should return the old value
        previous = json.put("key1", "value2");
        assertEquals("value1", previous);
        assertEquals("value2", json.get("key1"));

        // The hash code must be recomputed because the internal state changed
        int hashAfterSecondPut = json.hashCode();
        assertNotEquals("Hash code should change after modifying the map", hashAfterFirstPut, hashAfterSecondPut);

        // Adding a new key should also return null and change the hash again
        previous = json.put("key2", 123);
        assertNull("Putting a new key should return null", previous);
        assertEquals(123, json.get("key2"));

        int hashAfterThirdPut = json.hashCode();
        assertNotEquals("Hash code should change after adding a new entry", hashAfterSecondPut, hashAfterThirdPut);
    }
}
