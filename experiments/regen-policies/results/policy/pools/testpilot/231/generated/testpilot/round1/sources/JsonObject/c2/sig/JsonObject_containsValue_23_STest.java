package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsValue_23_STest {

    @Test
    public void testContainsValue() {
        // Build a JsonObject with a variety of values
        JsonObject jo = new JsonObject();
        jo.put("intKey", 42);
        jo.put("stringKey", "hello");
        jo.put("nullKey", null);
        JsonObject inner = new JsonObject();
        inner.put("innerKey", "innerValue");
        jo.put("objectKey", inner);

        // Positive cases – values that are present
        assertTrue("Should contain integer value 42", jo.containsValue(42));
        // Same logical value but a different Integer instance
        assertTrue("Should contain Integer.valueOf(42)", jo.containsValue(Integer.valueOf(42)));
        assertTrue("Should contain string value 'hello'", jo.containsValue("hello"));
        assertTrue("Should contain null value", jo.containsValue(null));
        assertTrue("Should contain nested JsonObject", jo.containsValue(inner));

        // Negative cases – values that are not present
        assertFalse("Should not contain integer value 99", jo.containsValue(99));
        assertFalse("Should not contain string value 'world'", jo.containsValue("world"));
        assertFalse("Should not contain a different JsonObject instance", jo.containsValue(new JsonObject()));
    }
}
