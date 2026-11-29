package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonValue_hasId_17_STest {

    @Test
    public void testHasId() throws Exception {
        // Create a JsonValue with no id set – hasId() should be false.
        JsonValue jsonValue = new JsonValue(null);
        assertFalse("JsonValue should not have an id initially", jsonValue.hasId());

        // Use reflection to inject an id into the JsonValue instance.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(jsonValue, 42L);   // any non‑null Long value

        // Now hasId() must return true.
        assertTrue("JsonValue should report having an id after it is set", jsonValue.hasId());
    }
}
