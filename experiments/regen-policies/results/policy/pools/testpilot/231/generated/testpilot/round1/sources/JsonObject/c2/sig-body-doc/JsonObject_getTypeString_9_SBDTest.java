package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getTypeString_9_SBDTest {

    @Test
    public void testGetTypeString() throws Exception {
        JsonObject obj = new JsonObject();

        // Initially there is no @type information
        assertNull("Initially getTypeString() should return null", obj.getTypeString());

        // Try to set the type string via a public setter; if it does not exist,
        // fall back to setting the private field directly via reflection.
        try {
            JsonObject.class.getMethod("setTypeString", String.class)
                    .invoke(obj, "com.example.MyClass");
        } catch (NoSuchMethodException ignored) {
            java.lang.reflect.Field field = JsonObject.class.getDeclaredField("typeString");
            field.setAccessible(true);
            field.set(obj, "com.example.MyClass");
        }

        // The getter should now return the value that was set.
        assertEquals("com.example.MyClass", obj.getTypeString());
    }
}
