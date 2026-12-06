package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setJavaType_12_STest {

    @Test
    public void testSetJavaType() {
        // Create a JsonValue instance (the constructor that accepts an Object is available in json‑io)
        JsonValue jsonValue = new JsonValue(null);

        // Initially the java type should be null
        assertNull("Initial java type should be null", jsonValue.getJavaType());

        // Set a concrete type and verify it is stored
        jsonValue.setJavaType(Integer.class);
        assertEquals("Java type should be Integer.class after setting it", Integer.class, jsonValue.getJavaType());

        // Change the type to another class and verify the update
        jsonValue.setJavaType(java.util.List.class);
        assertEquals("Java type should be List.class after changing it", java.util.List.class, jsonValue.getJavaType());

        // Setting the type to null should clear the stored type
        jsonValue.setJavaType(null);
        assertNull("Java type should be null after setting it to null", jsonValue.getJavaType());
    }
}
