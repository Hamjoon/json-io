package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() {
        // Create a JsonValue instance using the default constructor.
        JsonValue jsonValue = new JsonValue();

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
