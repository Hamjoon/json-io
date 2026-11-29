package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsValue_16_SBTest {

    @Test
    public void testContainsValue() {
        // Arrange: create a JsonObject and populate it with diverse values
        JsonObject json = new JsonObject();
        json.put("intKey", 42);               // Integer value
        json.put("stringKey", "hello world"); // String value
        json.put("nullKey", null);            // Explicit null value
        json.put("boolKey", Boolean.TRUE);    // Boolean value

        // Act & Assert: verify that containsValue correctly identifies present values
        assertTrue("Should contain the Integer value 42", json.containsValue(42));
        assertTrue("Should contain the String value \"hello world\"", json.containsValue("hello world"));
        assertTrue("Should contain a null value", json.containsValue(null));
        assertTrue("Should contain the Boolean value true", json.containsValue(Boolean.TRUE));

        // Act & Assert: verify that containsValue correctly reports absent values
        assertFalse("Should not contain the Integer value 99", json.containsValue(99));
        assertFalse("Should not contain the String value \"absent\"", json.containsValue("absent"));
        assertFalse("Should not contain the Boolean value false", json.containsValue(Boolean.FALSE));

        // Edge case: a different numeric type that is equal in value but not the same object
        assertFalse("Should not consider a Long with the same numeric value as present", json.containsValue(42L));
    }
}
