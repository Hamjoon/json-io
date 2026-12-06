// Use this package and copy the imports your test needs.
package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getValue_10_SBTest {

    @Test
    public void testGetValue() {
        // Create an empty JsonObject
        JsonObject jo = new JsonObject();

        // 1. When no "@value" entry exists, getValue() should return null
        assertNull("Expected null when no @value entry is present", jo.getValue());

        // 2. Store a String under the "@value" key and verify it is returned
        String expectedString = "testString";
        jo.put(JsonObject.VALUE, expectedString);
        assertEquals("String value should be returned by getValue()", expectedString, jo.getValue());

        // 3. Overwrite the value with an Integer and verify the new value is returned
        Integer expectedInt = 42;
        jo.put(JsonObject.VALUE, expectedInt);
        assertEquals("Integer value should be returned by getValue()", expectedInt, jo.getValue());

        // 4. Explicitly set the value to null and verify getValue() returns null again
        jo.put(JsonObject.VALUE, null);
        assertNull("Explicit null should be returned by getValue()", jo.getValue());
    }
}
