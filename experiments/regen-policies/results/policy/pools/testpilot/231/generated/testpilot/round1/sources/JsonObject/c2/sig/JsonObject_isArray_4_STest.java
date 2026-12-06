package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// com.cedarsoftware.io.JsonObject
// public boolean isArray()
public class JsonObject_isArray_4_STest {

    @Test
    public void testIsArray() {
        // JsonObject created from a List should report true for isArray()
        List<Integer> list = Arrays.asList(1, 2, 3);
        JsonObject arrayObj = new JsonObject(list);
        assertTrue("JsonObject constructed from a List must be identified as an array", arrayObj.isArray());

        // JsonObject created from a Map should report false for isArray()
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");
        JsonObject mapObj = new JsonObject(map);
        assertFalse("JsonObject constructed from a Map must not be identified as an array", mapObj.isArray());
    }
}
