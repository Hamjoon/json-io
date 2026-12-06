package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class JsonObject_getKeys_7_SBTest {

    @Test
    public void testGetKeys() throws Exception {
        // Create an empty JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Prepare a known keys array
        Object[] expectedKeys = new Object[] { "first", "second", "third" };

        // Inject the keys array into the JsonObject via reflection
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jsonObject, expectedKeys);

        // Invoke the method under test
        Object[] actualKeys = jsonObject.getKeys();

        // Verify that the returned array is the exact same instance
        assertSame("JsonObject#getKeys should return the internal keys array instance", expectedKeys, actualKeys);

        // Additionally verify the content of the array
        assertArrayEquals("The content of the returned keys array should match the injected values", expectedKeys, actualKeys);
    }
}
