package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class JsonValue_setType_12_SDTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange: use a concrete JsonValue implementation (JsonObject) so we can instantiate it.
        JsonValue jsonValue = new JsonObject();   // JsonObject is a concrete subclass of JsonValue

        // Act: set the type to a known concrete class (java.util.List in this case).
        Type expectedType = List.class;
        jsonValue.setType(expectedType);

        // Assert: the type stored inside the JsonValue must be the one we set.
        assertEquals("The type returned by getType() should match the one set via setType()",
                     expectedType, jsonValue.getType());

        // Additionally, JsonValue keeps a cached class name for the type.
        // The field is private, so we obtain it via reflection.
        Field classNameField = JsonValue.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        String cachedClassName = (String) classNameField.get(jsonValue);

        assertEquals("The cached class name should correspond to the type's name",
                     List.class.getName(), cachedClassName);
    }
}
