package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_put_19_SBTest {

    @Test
    public void testPut() {
        // Arrange: create a fresh JsonObject
        JsonObject jsonObject = new JsonObject();

        // Act & Assert: first insertion should return null (no previous value)
        Object previous = jsonObject.put("key1", "value1");
        assertNull("First put should return null because the key was not present", previous);
        assertEquals("value1", jsonObject.get("key1"));

        // Act & Assert: second insertion with the same key should return the previous value
        previous = jsonObject.put("key1", "value2");
        assertEquals("value1", previous);
        assertEquals("value2", jsonObject.get("key1"));

        // Act & Assert: inserting a different key works independently
        previous = jsonObject.put(42, 100);
        assertNull(previous);
        assertEquals(100, jsonObject.get(42));

        // Act & Assert: updating the numeric key returns the old value
        previous = jsonObject.put(42, 200);
        assertEquals(100, previous);
        assertEquals(200, jsonObject.get(42));
    }
}
