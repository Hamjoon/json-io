package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

public class JsonValue_setType_12_STest {

    @Test
    public void testSetType() throws Exception {
        // Arrange: create a JsonValue instance (default constructor is available in the library)
        JsonValue jsonValue = new JsonValue();

        // Act & Assert: set a concrete type and verify the private 'type' field is updated
        jsonValue.setType(List.class);
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        Object storedType = typeField.get(jsonValue);
        assertEquals("The type field should be set to List.class", List.class, storedType);

        // Act & Assert: set the type to null and verify the field is cleared
        jsonValue.setType(null);
        assertNull("The type field should be null after setting null", typeField.get(jsonValue));
    }
}
