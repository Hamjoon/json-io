package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_setValue_9_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange: create a JsonObject and obtain the internal key used for the value
        JsonObject json = new JsonObject();
        Field valueField = JsonObject.class.getDeclaredField("VALUE");
        valueField.setAccessible(true);
        String valueKey = (String) valueField.get(null); // static field

        // Act: set a first value
        String first = "firstValue";
        json.setValue(first);

        // Assert: the map contains the key and the correct value
        assertTrue("JsonObject should contain the internal value key after setValue", json.containsKey(valueKey));
        assertEquals("The stored value should match the first value set", first, json.get(valueKey));

        // Act: set a second value, overwriting the first
        Integer second = 42;
        json.setValue(second);

        // Assert: the key is still present and now maps to the second value
        assertTrue("JsonObject should still contain the internal value key after second setValue", json.containsKey(valueKey));
        assertEquals("The stored value should be overwritten by the second value", second, json.get(valueKey));
    }
}
