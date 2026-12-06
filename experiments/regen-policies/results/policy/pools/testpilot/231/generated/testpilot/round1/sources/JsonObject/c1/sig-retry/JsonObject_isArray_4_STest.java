package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonObject#isArray()}.
 */
public class JsonObject_isArray_4_STest {

    @Test
    public void testIsArray() throws Exception {
        // By default a newly constructed JsonObject should not be an array.
        JsonObject defaultObj = new JsonObject();
        assertFalse("A freshly created JsonObject should report isArray() == false",
                defaultObj.isArray());

        // Force the internal type to ARRAY via reflection.
        JsonObject forcedArrayObj = new JsonObject();

        // JsonObject stores its kind in a private enum field called "type".
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(forcedArrayObj, JsonObject.Type.ARRAY);

        assertTrue("When the internal type is set to ARRAY, isArray() must return true",
                forcedArrayObj.isArray());
    }
}
