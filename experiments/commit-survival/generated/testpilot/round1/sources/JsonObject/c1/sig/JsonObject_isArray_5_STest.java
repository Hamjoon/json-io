package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_isArray_5_STest {

    @Test
    public void testIsArray() throws Exception {
        // A freshly created JsonObject should not be an array
        JsonObject obj = new JsonObject();
        assertFalse("New JsonObject should not be an array", obj.isArray());

        // Force the internal 'array' flag to true via reflection
        Field arrayFlag = JsonObject.class.getDeclaredField("array");
        arrayFlag.setAccessible(true);
        arrayFlag.setBoolean(obj, true);

        // Now isArray() must report true
        assertTrue("JsonObject should report true after internal array flag is set", obj.isArray());
    }
}
