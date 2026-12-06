package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_setJavaType_12_STest {

    @Test
    public void testSetJavaType() throws Exception {
        // Create a JsonValue instance (the constructor that accepts an Object is the most common)
        JsonValue jsonValue = new JsonValue(null);

        // Access the private 'javaType' field via reflection
        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);

        // Initially the javaType should be null
        assertNull("javaType should be null before setting", javaTypeField.get(jsonValue));

        // Set a concrete type and verify the field is updated
        jsonValue.setJavaType(String.class);
        assertEquals("javaType should be set to String.class", String.class, javaTypeField.get(jsonValue));

        // Change to another type and verify the update
        jsonValue.setJavaType(Integer.class);
        assertEquals("javaType should be updated to Integer.class", Integer.class, javaTypeField.get(jsonValue));

        // Setting the type to null should clear the field
        jsonValue.setJavaType(null);
        assertNull("javaType should be null after setting null", javaTypeField.get(jsonValue));
    }
}
