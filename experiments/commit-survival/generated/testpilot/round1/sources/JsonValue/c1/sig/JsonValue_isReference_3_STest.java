package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() throws Exception {
        // Create a JsonValue instance and force its internal reference flag to true
        JsonValue referenceValue = new JsonValue();
        Field referenceField = JsonValue.class.getDeclaredField("reference");
        referenceField.setAccessible(true);
        referenceField.setBoolean(referenceValue, true);

        // The method should report true when the flag is set
        assertTrue("JsonValue.isReference() should return true when the internal reference flag is true",
                referenceValue.isReference());

        // Create another JsonValue instance and ensure its reference flag is false
        JsonValue nonReferenceValue = new JsonValue();
        referenceField.setBoolean(nonReferenceValue, false);

        // The method should report false when the flag is not set
        assertFalse("JsonValue.isReference() should return false when the internal reference flag is false",
                nonReferenceValue.isReference());
    }
}
