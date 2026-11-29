package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;

/**
 * Tests for {@link JsonObject#isMap()}.
 */
public class JsonObject_isMap_3_STest {

    @Test
    public void testIsMap() {
        // -----------------------------------------------------------------
        // 1) JsonObject that wraps a Map – should report true.
        // -----------------------------------------------------------------
        JsonObject mapObj = new JsonObject();
        // the default JsonObject behaves like a Map; add a simple entry.
        mapObj.put("name", "Cedars");
        assertTrue("A JsonObject that contains map entries must return true for isMap()", mapObj.isMap());

        // -----------------------------------------------------------------
        // 2) JsonObject that wraps a List – should report false.
        // -----------------------------------------------------------------
        // JsonObject has a constructor that accepts an Object; passing a List
        // forces the internal representation to be an array rather than a map.
        JsonObject listObj = new JsonObject(new ArrayList<>(Arrays.asList(1, 2, 3)));
        assertFalse("A JsonObject constructed from a List must return false for isMap()", listObj.isMap());

        // -----------------------------------------------------------------
        // 3) Explicitly constructed with a Map – also true.
        // -----------------------------------------------------------------
        JsonObject explicitMap = new JsonObject(new LinkedHashMap<>());
        explicitMap.put("key", "value");
        assertTrue("A JsonObject constructed from a Map must return true for isMap()", explicitMap.isMap());
    }
}
