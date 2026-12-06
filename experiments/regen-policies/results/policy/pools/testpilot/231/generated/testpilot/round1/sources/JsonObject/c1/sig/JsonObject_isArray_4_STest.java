package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#isArray()}.
 */
public class JsonObject_isArray_4_STest {

    @Test
    public void testIsArray() throws Exception {
        // By default a newly constructed JsonObject should not be an array.
        JsonObject defaultObj = new JsonObject();
        assertFalse("A freshly created JsonObject should report isArray() == false", defaultObj.isArray());

        // Force the internal 'array' flag to true via reflection.
        JsonObject forcedArrayObj = new JsonObject();
        Field arrayFlag = JsonObject.class.getDeclaredField("array");
        arrayFlag.setAccessible(true);
        arrayFlag.setBoolean(forcedArrayObj, true);

        assertTrue("When the internal array flag is set, isArray() must return true", forcedArrayObj.isArray());
    }
}
