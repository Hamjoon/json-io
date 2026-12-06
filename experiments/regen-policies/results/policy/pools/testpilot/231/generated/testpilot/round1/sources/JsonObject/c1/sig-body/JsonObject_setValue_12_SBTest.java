package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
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

        Field valueKeyField = JsonObject.class.getDeclaredField("VALUE");
        valueKeyField.setAccessible(true);
        String valueKey = (String) valueKeyField.get(null);

        assertTrue("jsonStore should contain the VALUE key", jsonStore.containsKey(valueKey));
        assertEquals("jsonStore should hold the new value", "newValue", jsonStore.get(valueKey));
    }
}
