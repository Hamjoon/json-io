package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_setTypeString_10_SBTest {

    @Test
    public void testSetTypeString() throws Exception {
        // Arrange: create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Act & Assert: set a non‑null type string and verify the private field is updated
        String firstType = "MyCustomType";
        jsonObject.setTypeString(firstType);
        Field typeField = JsonObject.class.getDeclaredField("typeString");
        typeField.setAccessible(true);
        assertEquals("The typeString field should contain the value set via setTypeString",
                     firstType, typeField.get(jsonObject));

        // Act & Assert: set the type string to null and verify the field becomes null
        jsonObject.setTypeString(null);
        assertNull("The typeString field should be null after setting a null value",
                   typeField.get(jsonObject));
    }
}
