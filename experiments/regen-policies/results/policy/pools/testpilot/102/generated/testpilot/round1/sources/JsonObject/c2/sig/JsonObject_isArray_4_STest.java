package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_isArray_4_STest {

    @Test
    public void testIsArray() {
        // Array backed JsonObject (primitive array)
        JsonObject primitiveArray = new JsonObject(new int[]{1, 2, 3});
        assertTrue("Primitive array should be reported as an array", primitiveArray.isArray());

        // Array backed JsonObject (List implementation)
        JsonObject listArray = new JsonObject(Arrays.asList("a", "b", "c"));
        assertTrue("List should be reported as an array", listArray.isArray());

        // Non‑array JsonObject (Map implementation)
        JsonObject mapObject = new JsonObject(new HashMap<String, Object>());
        assertFalse("Map should not be reported as an array", mapObject.isArray());

        // Empty JsonObject (no underlying value) – should be false
        JsonObject emptyObject = new JsonObject();
        assertFalse("Empty JsonObject should not be reported as an array", emptyObject.isArray());
    }
}
