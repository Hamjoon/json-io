package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link JsonObject#getValue()} method.
 */
public class JsonObject_getValue_11_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: create a JsonObject and inject a backing store containing the VALUE key.
        JsonObject jsonObject = new JsonObject(); // assumes a no‑arg constructor is available

        // Prepare a map that mimics the internal jsonStore.
        Map<String, Object> backingStore = new HashMap<>();
        String expected = "expectedValue";
        backingStore.put("VALUE", expected);   // the constant used inside JsonObject

        // Use reflection to set the private jsonStore field.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, backingStore);

        // Act: retrieve the value via the public method.
        Object actual = jsonObject.getValue();

        // Assert: the returned value matches what we placed in the store.
        assertEquals("JsonObject#getValue() should return the object stored under the VALUE key",
                     expected, actual);
    }
}
