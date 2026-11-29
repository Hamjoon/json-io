package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() throws Exception {
        // Create a JsonValue instance using the no‑arg constructor (present in json‑io).
        JsonValue jsonValue = new JsonValue();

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
