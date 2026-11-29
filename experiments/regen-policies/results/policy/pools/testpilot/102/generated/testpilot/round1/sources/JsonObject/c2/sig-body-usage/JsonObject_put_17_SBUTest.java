package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_put_17_SBUTest {

    @Test
    public void testPut() throws Exception {
        // Create a fresh JsonObject
        JsonObject jsonObject = new JsonObject();

        // -----------------------------------------------------------------
        // 1. Verify that the internal hash cache is cleared after a put()
        // -----------------------------------------------------------------
        // The JsonObject class contains a private field named "hash" that is
        // set to null each time put() is called.  We initialise it with a
        // non‑null value via reflection, invoke put(), then assert that it
        // has been cleared.
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        // simulate a previously cached hash code
        hashField.set(jsonObject, Integer.valueOf(999));

        // perform the put operation
        Object previous = jsonObject.put("firstKey", "firstValue");

        // the previous value should be null because the key did not exist
        assertNull("Previous value for a new key must be null", previous);

        // after the put the hash field must be cleared (null)
        assertNull("Internal hash cache must be cleared after put()", hashField.get(jsonObject));

        // -----------------------------------------------------------------
        // 2. Verify that the key/value pair is stored in the underlying map
        // -----------------------------------------------------------------
        // JsonObject delegates storage to a private field named "jsonStore".
        // We obtain that map via reflection and check its contents.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> store = (Map<Object, Object>) storeField.get(jsonObject);

        assertTrue("jsonStore must contain the inserted key", store.containsKey("firstKey"));
        assertEquals("jsonStore must contain the correct value", "firstValue", store.get("firstKey"));

        // -----------------------------------------------------------------
        // 3. Verify that a subsequent put returns the previous value
        // -----------------------------------------------------------------
        Object returned = jsonObject.put("firstKey", "secondValue");
        assertEquals("put() must return the previous value associated with the key", "firstValue", returned);
        assertEquals("The value must be updated in the store", "secondValue", store.get("firstKey"));
    }
}
