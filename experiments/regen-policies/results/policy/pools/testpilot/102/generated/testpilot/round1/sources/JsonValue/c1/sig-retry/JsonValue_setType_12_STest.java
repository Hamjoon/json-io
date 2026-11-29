package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_setType_12_STest {

    // Obtain an instance of sun.misc.Unsafe to allocate an abstract class without invoking a constructor
    private static final sun.misc.Unsafe UNSAFE;
    static {
        try {
            Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            UNSAFE = (sun.misc.Unsafe) f.get(null);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Test
    public void testSetType() throws Exception {
        // Allocate a JsonValue instance despite it being abstract
        JsonValue jsonValue = (JsonValue) UNSAFE.allocateInstance(JsonValue.class);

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
