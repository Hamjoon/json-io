package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() throws Exception {
        // JsonValue is abstract, so we use a concrete subclass (JsonObject) for testing.
        JsonValue jsonValue = new JsonObject();   // JsonObject has a public no‑arg constructor.

        // By default a freshly created JsonValue should not be a reference.
        assertFalse("A new JsonValue should not be a reference", jsonValue.isReference());

        // The internal flag that drives isReference() is a private boolean field.
        // In the current json‑io implementation this field is named "reference".
        Field referenceField = JsonValue.class.getDeclaredField("reference");
        referenceField.setAccessible(true);

        // Flip the flag to true and verify that isReference() reflects the change.
        referenceField.setBoolean(jsonValue, true);
        assertTrue("JsonValue should report true after the reference flag is set", jsonValue.isReference());

        // Reset the flag to false and verify again.
        referenceField.setBoolean(jsonValue, false);
        assertFalse("JsonValue should report false after the reference flag is cleared", jsonValue.isReference());
    }
}
