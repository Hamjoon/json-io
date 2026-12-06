package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsValue_21_STest {

    @Test
    public void testContainsValue() {
        // Arrange: create a JsonObject with a variety of values
        JsonObject jo = new JsonObject();
        jo.put("a", 1);                     // Integer value
        jo.put("b", "text");                // String value
        jo.put("c", null);                  // Null value
        JsonObject nested = new JsonObject(); // Nested JsonObject
        nested.put("inner", "value");
        jo.put("d", nested);                // Store nested object

        // Act & Assert: values that should be reported as present
        assertTrue("JsonObject should contain the integer 1", jo.containsValue(1));
        assertTrue("JsonObject should contain the string \"text\"", jo.containsValue("text"));
        assertTrue("JsonObject should contain a null value", jo.containsValue(null));
        assertTrue("JsonObject should contain the nested JsonObject instance", jo.containsValue(nested));

        // Act & Assert: values that should be reported as absent
        assertFalse("JsonObject should not contain the integer 2", jo.containsValue(2));
        assertFalse("JsonObject should be case‑sensitive for strings", jo.containsValue("Text"));
        assertFalse("JsonObject should not match a different JsonObject instance", jo.containsValue(new JsonObject()));
    }
}
