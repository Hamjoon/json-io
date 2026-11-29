package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsValue_23_STest {

    @Test
    public void testContainsValue() {
        // Arrange: create a JsonObject and populate it with diverse values
        JsonObject json = new JsonObject();
        json.put("intKey", 42);
        json.put("stringKey", "hello world");
        json.put("nullKey", null);
        json.put("booleanKey", Boolean.TRUE);
        json.put("listKey", java.util.Arrays.asList(1, 2, 3));

        // Act & Assert: verify that containsValue correctly identifies present values
        assertTrue("Should contain integer value 42", json.containsValue(42));
        assertTrue("Should contain string value \"hello world\"", json.containsValue("hello world"));
        assertTrue("Should contain Boolean.TRUE", json.containsValue(Boolean.TRUE));
        assertTrue("Should contain null value", json.containsValue(null));
        assertTrue("Should contain the list instance", json.containsValue(java.util.Arrays.asList(1, 2, 3)));

        // Act & Assert: verify that containsValue returns false for absent values
        assertFalse("Should not contain integer value 99", json.containsValue(99));
        assertFalse("Should not contain string value \"goodbye\"", json.containsValue("goodbye"));
        assertFalse("Should not contain Boolean.FALSE", json.containsValue(Boolean.FALSE));
        assertFalse("Should not contain a different list instance", json.containsValue(java.util.Arrays.asList(3, 2, 1)));

        // Edge case: value that is equal but not the same instance (Integer caching)
        Integer cached = 42; // autoboxed, may be cached
        Integer newInt = new Integer(42);
        assertTrue("Should contain value equal to new Integer(42)", json.containsValue(newInt));
        // Ensure that the method does not rely on reference equality
        assertSame("The stored value should be the same object as the cached Integer", cached, json.get("intKey"));
    }
}
