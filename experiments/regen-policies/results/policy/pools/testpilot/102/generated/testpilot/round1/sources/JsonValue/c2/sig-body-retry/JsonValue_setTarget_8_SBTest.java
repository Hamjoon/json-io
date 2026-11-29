package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_setTarget_8_SBTest {

    @Test
    public void testSetTarget() throws Exception {
        // Create a fresh JsonValue instance using an anonymous subclass
        JsonValue jv = new JsonValue() {};

        // Access the private fields to verify internal state changes
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // ---- Test non‑null target ----
        String payload = "hello world";
        Object returned = jv.setTarget(payload);

        // Verify the method returns the same object
        assertSame("setTarget should return the supplied object", payload, returned);

        // Verify internal fields are updated correctly
        assertSame("Internal target should be set to the supplied object", payload, targetField.get(jv));
        assertEquals("Internal type should be set to the class of the supplied object",
                     String.class, typeField.get(jv));

        // ---- Test null target ----
        returned = jv.setTarget(null);

        // Method should return null
        assertNull("setTarget should return null when supplied null", returned);

        // Internal target should now be null
        assertNull("Internal target should be null after setting null", targetField.get(jv));

        // Internal type should remain unchanged (still String.class)
        assertEquals("Internal type should remain unchanged after setting null",
                     String.class, typeField.get(jv));
    }
}
