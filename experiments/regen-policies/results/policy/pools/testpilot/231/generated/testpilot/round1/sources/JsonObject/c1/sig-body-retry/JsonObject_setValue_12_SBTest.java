package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class JsonObject_setValue_12_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange: create a JsonObject and give it an initial value
        JsonObject jsonObject = new JsonObject();
        jsonObject.setValue("initial");

        // Act: set a new value
        jsonObject.setValue("newValue");

        // Assert: the public getter reflects the new value
        assertEquals("newValue", jsonObject.getValue());

        // Assert: the internal hash field is cleared (set to null)
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        Object hash = hashField.get(jsonObject);
        assertNull("hash field should be cleared after setValue", hash);

        // Assert: the internal jsonStore map contains the new value under the VALUE key
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonStore = (Map<String, Object>) storeField.get(jsonObject);

        // The key used by JsonObject to store the value is a constant named VALUE.
        // If the constant is not present (e.g., renamed), fall back to the literal "value".
        String valueKey;
        try {
            Field valueKeyField = JsonObject.class.getDeclaredField("VALUE");
            valueKeyField.setAccessible(true);
            valueKey = (String) valueKeyField.get(null);
        } catch (NoSuchFieldException e) {
            // Default to the known key used by JsonObject implementation
            valueKey = "value";
        }

        assertTrue("jsonStore should contain the VALUE key", jsonStore.containsKey(valueKey));
        assertEquals("jsonStore should hold the new value", "newValue", jsonStore.get(valueKey));
    }
}
