package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonObject_put_17_STest {

    @Test
    public void testPut() {
        JsonObject jo = new JsonObject();

        // 1. Adding a new key should return null and store the value
        Object previous = jo.put("key1", "value1");
        assertNull("First insertion of a key must return null", previous);
        assertEquals("value1", jo.get("key1"));

        // 2. Adding a second distinct key behaves the same
        previous = jo.put("key2", 123);
        assertNull("Insertion of a new distinct key must return null", previous);
        assertEquals(123, jo.get("key2"));

        // 3. Overwriting an existing key returns the old value and updates the mapping
        previous = jo.put("key1", "newValue");
        assertEquals("value1", previous);
        assertEquals("newValue", jo.get("key1"));

        // 4. The size reflects the number of unique keys
        assertEquals(2, jo.size());

        // 5. Null keys are permitted (JsonObject mirrors java.util.Map behavior)
        previous = jo.put(null, "nullKey");
        assertNull("First insertion of a null key must return null", previous);
        assertEquals("nullKey", jo.get(null));

        // 6. Overwriting a null key returns the previous value
        previous = jo.put(null, "nullKey2");
        assertEquals("nullKey", previous);
        assertEquals("nullKey2", jo.get(null));
    }
}
