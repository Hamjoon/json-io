package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonObject_isArray_5_STest {

    @Test
    public void testIsArray() throws Exception {
        // A freshly created JsonObject should not be an array
        JsonObject obj = new JsonObject();
        assertFalse("New JsonObject should not be an array", obj.isArray());

        // The internal flag that backs isArray() is named differently in different
        // versions of json‑io.  Try the known possible names and set it to true.
        Field arrayFlag;
        try {
            // Most recent versions use a private boolean field called "array"
            arrayFlag = JsonObject.class.getDeclaredField("array");
        } catch (NoSuchFieldException e) {
            // Older versions used the name "isArray"
            arrayFlag = JsonObject.class.getDeclaredField("isArray");
        }
        arrayFlag.setAccessible(true);
        arrayFlag.setBoolean(obj, true);

        // Now isArray() must report true
        assertTrue("JsonObject should report true after internal array flag is set", obj.isArray());
    }
}
