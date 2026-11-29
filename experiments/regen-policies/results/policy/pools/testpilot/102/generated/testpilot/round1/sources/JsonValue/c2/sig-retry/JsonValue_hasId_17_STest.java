package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonValue_hasId_17_STest {

    @Test
    public void testHasId() throws Exception {
        // Use a concrete subclass of JsonValue (JsonObject) because JsonValue is abstract.
        JsonValue jsonValue = new JsonObject();   // JsonObject extends JsonValue and has a public no‑arg constructor
        assertFalse("JsonValue should not have an id initially", jsonValue.hasId());

        // Inject an id via reflection.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(jsonValue, 42L);   // any non‑null Long value

        // Now hasId() must return true.
        assertTrue("JsonValue should report having an id after it is set", jsonValue.hasId());
    }
}
