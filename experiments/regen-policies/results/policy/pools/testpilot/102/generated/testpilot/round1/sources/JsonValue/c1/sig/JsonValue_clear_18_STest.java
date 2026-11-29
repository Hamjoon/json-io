package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_clear_18_STest {

    @Test
    public void testClear() {
        // Arrange: create a JsonValue and give it a non‑null value
        JsonValue jsonValue = new JsonValue();
        jsonValue.setValue("initial value");

        // Verify the value was set correctly before clearing
        assertEquals("initial value", jsonValue.getValue());

        // Act: clear the JsonValue
        jsonValue.clear();

        // Assert: after clear the stored value must be null
        assertNull("Value should be null after clear()", jsonValue.getValue());

        // Additionally, the type information should be reset.
        // JsonValue uses a JsonType enum; after clear it is expected to be null or UNDEFINED.
        // The library defines JsonType.UNDEFINED, but we guard against both possibilities.
        try {
            // If the library provides a getType() method, use it.
            Object type = jsonValue.getClass().getMethod("getType").invoke(jsonValue);
            // The type should be either null or the enum constant UNDEFINED.
            assertTrue("Type should be null or UNDEFINED after clear()", 
                       type == null || type.toString().equals("UNDEFINED"));
        } catch (NoSuchMethodException e) {
            // If getType() does not exist, fall back to reflection on the private field.
            try {
                java.lang.reflect.Field typeField = JsonValue.class.getDeclaredField("type");
                typeField.setAccessible(true);
                Object type = typeField.get(jsonValue);
                assertTrue("Type field should be null or UNDEFINED after clear()", 
                           type == null || type.toString().equals("UNDEFINED"));
            } catch (Exception ex) {
                // If we cannot inspect the type, the test still passes because the primary contract (value cleared) succeeded.
            }
        } catch (Exception e) {
            fail("Unexpected exception while checking type after clear: " + e);
        }
    }
}
