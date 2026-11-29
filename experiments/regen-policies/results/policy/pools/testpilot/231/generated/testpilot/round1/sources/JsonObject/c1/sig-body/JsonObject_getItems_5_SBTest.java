package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_getItems_5_SBTest {

    @Test
    public void testGetItems() throws Exception {
        // Create a JsonObject instance (assumes a public no‑arg constructor)
        JsonObject jsonObject = new JsonObject();

        // Access the private 'items' field via reflection
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);

        // 1. Verify that a populated array is returned unchanged
        Object[] expected = new Object[] { "string", 42, true };
        itemsField.set(jsonObject, expected);
        Object[] actual = jsonObject.getItems();
        assertArrayEquals("The returned array should match the one set via reflection", expected, actual);

        // 2. Verify that a null value is returned when the field is null
        itemsField.set(jsonObject, null);
        assertNull("getItems() should return null when the internal items field is null", jsonObject.getItems());
    }
}
