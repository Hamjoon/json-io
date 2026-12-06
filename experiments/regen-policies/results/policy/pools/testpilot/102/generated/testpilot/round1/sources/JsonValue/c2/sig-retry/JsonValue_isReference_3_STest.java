package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() {
        // Create a concrete JsonValue instance via an anonymous subclass.
        JsonValue jsonValue = new JsonValue() {
            @Override public Object getValue() { return null; }
            @Override public boolean isObject() { return false; }
            @Override public boolean isArray() { return false; }
            @Override public boolean isString() { return false; }
            @Override public boolean isNumber() { return false; }
            @Override public boolean isBoolean() { return false; }
            @Override public boolean isNull() { return false; }
        };

        // By default the reference flag should be false.
        assertFalse("Default JsonValue should not be a reference", jsonValue.isReference());

        // Use reflection to set the private/protected 'reference' field to true.
        try {
            java.lang.reflect.Field refField = JsonValue.class.getDeclaredField("reference");
            refField.setAccessible(true);
            refField.setBoolean(jsonValue, true);
        } catch (Exception e) {
            fail("Unable to set the 'reference' field via reflection: " + e);
        }

        // Now isReference() should return true.
        assertTrue("JsonValue should report as a reference after flag is set", jsonValue.isReference());
    }
}
