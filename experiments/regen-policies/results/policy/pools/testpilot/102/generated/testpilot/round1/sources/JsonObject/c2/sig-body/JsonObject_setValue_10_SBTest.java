package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_setValue_10_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange – create a fresh JsonObject and a sample value
        JsonObject jsonObject = new JsonObject();
        String expected = "sample value";

        // Act – set the value
        jsonObject.setValue(expected);

        // Assert – the internal jsonStore must contain the value under the VALUE key
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonStore = (Map<String, Object>) jsonStoreField.get(jsonObject);

        // The key used by JsonObject is a private static final field named VALUE
        Field valueKeyField = JsonObject.class.getDeclaredField("VALUE");
        valueKeyField.setAccessible(true);
        String valueKey = (String) valueKeyField.get(null);

        assertTrue("jsonStore should contain the VALUE key", jsonStore.containsKey(valueKey));
        assertEquals("jsonStore should map VALUE key to the supplied object", expected, jsonStore.get(valueKey));

        // Assert – the cached hash must be cleared (set to null) after setValue
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        Object hash = hashField.get(jsonObject);
        assertNull("hash field should be cleared (null) after setValue", hash);
    }
}
