package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonObject;   // corrected import
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonObject_setJsonArray_7_STest {

    @Test
    public void testSetJsonArray() throws Exception {
        // Arrange – create a JsonObject and a sample array
        JsonObject jsonObject = new JsonObject();
        Object[] sampleArray = new Object[] { "text", 42, true };

        // Act – set the array on the JsonObject
        jsonObject.setJsonArray(sampleArray);

        // Assert – the private field jsonArray must now reference the same array
        Field jsonArrayField = JsonObject.class.getDeclaredField("jsonArray");
        jsonArrayField.setAccessible(true);
        assertSame("jsonArray field should reference the supplied array",
                sampleArray, jsonArrayField.get(jsonObject));

        // Also verify that no other JSON‑type fields have been unintentionally populated
        Field jsonMapField = JsonObject.class.getDeclaredField("jsonMap");
        jsonMapField.setAccessible(true);
        assertNull("jsonMap field should remain null", jsonMapField.get(jsonObject));

        Field jsonStringField = JsonObject.class.getDeclaredField("jsonString");
        jsonStringField.setAccessible(true);
        assertNull("jsonString field should remain null", jsonStringField.get(jsonObject));

        Field jsonNumberField = JsonObject.class.getDeclaredField("jsonNumber");
        jsonNumberField.setAccessible(true);
        assertNull("jsonNumber field should remain null", jsonNumberField.get(jsonObject));

        Field jsonBooleanField = JsonObject.class.getDeclaredField("jsonBoolean");
        jsonBooleanField.setAccessible(true);
        assertNull("jsonBoolean field should remain null", jsonBooleanField.get(jsonObject));

        Field jsonNullField = JsonObject.class.getDeclaredField("jsonNull");
        jsonNullField.setAccessible(true);
        assertNull("jsonNull field should remain null", jsonNullField.get(jsonObject));

        // Act – set the array to null and verify the field is cleared
        jsonObject.setJsonArray(null);
        assertNull("jsonArray field should be null after setting null", jsonArrayField.get(jsonObject));
    }
}
