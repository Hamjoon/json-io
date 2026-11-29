package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonObject_setJsonArray_7_STest {

    /**
     * Helper that uses reflection to read a private field from {@link JsonObject}.
     *
     * @param obj       the JsonObject instance
     * @param fieldName the name of the field to read
     * @return the value of the field, or {@code null} if the field is not present / inaccessible
     */
    private static Object getPrivateField(JsonObject obj, String fieldName) {
        try {
            Field f = JsonObject.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(obj);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + fieldName + "' on JsonObject", e);
        }
    }

    @Test
    public void testSetJsonArray() {
        // Create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Prepare a sample array with mixed types
        Object[] sampleArray = new Object[] { "string", 42, Boolean.TRUE };

        // Set the array on the JsonObject
        jsonObject.setJsonArray(sampleArray);

        // Verify that the internal array reference is the same as the one we passed
        assertSame(
                "The JsonObject should store the exact array instance provided",
                sampleArray,
                jsonObject.getJsonArray()
        );

        // According to JsonObject contract, setting a JSON array should clear any map representation.
        // The map field is private, so we inspect it via reflection.
        assertNull(
                "Setting a JSON array should clear the JSON map representation",
                getPrivateField(jsonObject, "jsonMap")
        );

        // Now set the array to null and verify that the internal state reflects this
        jsonObject.setJsonArray(null);
        assertNull(
                "After setting null, the JSON array should be null",
                jsonObject.getJsonArray()
        );

        // The map should remain null (no side‑effects)
        assertNull(
                "The JSON map should still be null after setting a null array",
                getPrivateField(jsonObject, "jsonMap")
        );
    }
}
