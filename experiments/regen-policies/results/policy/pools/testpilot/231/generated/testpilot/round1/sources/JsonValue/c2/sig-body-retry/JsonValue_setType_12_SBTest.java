package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;          // concrete implementation of JsonValue
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.TypeVariable;

public class JsonValue_setType_12_SBTest {

    @Test
    public void testSetType() throws Exception {
        // Use a concrete subclass of JsonValue (JsonObject) for testing
        JsonValue jsonValue = new JsonObject();

        // Helper to read the private 'type' field via reflection
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // 1. Setting null should leave type as null
        jsonValue.setType(null);
        assertNull("Type should remain null after setting null", typeField.get(jsonValue));

        // 2. Setting a resolved type (String.class) should store it
        jsonValue.setType(String.class);
        assertEquals("Type should be set to String.class", String.class, typeField.get(jsonValue));

        // 3. Setting the same type again should have no effect
        jsonValue.setType(String.class);
        assertEquals("Type should still be String.class after setting same type", String.class, typeField.get(jsonValue));

        // 4. Setting Object.class when a non‑null type is already present should be ignored
        jsonValue.setType(Object.class);
        assertEquals("Type should remain String.class after attempting to set Object.class", String.class, typeField.get(jsonValue));

        // 5. Setting an unresolved type (a TypeVariable) must throw JsonIoException
        // Create a generic class to obtain a TypeVariable instance
        class Generic<T> {}
        TypeVariable<?> typeVar = Generic.class.getTypeParameters()[0];

        try {
            jsonValue.setType(typeVar);
            fail("Expected JsonIoException when setting an unresolved TypeVariable");
        } catch (JsonIoException e) {
            // Expected path – verify the message contains the type name
            assertTrue("Exception message should mention the unresolved type",
                    e.getMessage().contains(typeVar.getTypeName()));
        }
    }
}
