package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_getKeys_7_SBTest {

    @Test
    public void testGetKeys() throws Exception {
        // Arrange: create a JsonObject and inject a known keys array via reflection
        JsonObject jsonObject = new JsonObject();

        Object[] expectedKeys = new Object[] { "first", "second", "third" };
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jsonObject, expectedKeys);

        // Act: retrieve the keys using the public getKeys() method
        Object[] actualKeys = jsonObject.getKeys();

        // Assert: the returned array is the exact same instance and contains the expected values
        assertSame("getKeys() should return the internal keys array instance", expectedKeys, actualKeys);
        assertArrayEquals("The contents of the keys array should match the injected values", expectedKeys, actualKeys);
    }
}
