package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link JsonObject#isArray()}.
 */
public class JsonObject_isArray_4_STest {

    @Test
    public void testIsArray() {
        // JSON array representation
        List<Integer> array = new ArrayList<>();
        array.add(1);
        array.add(2);
        JsonObject arrayObj = new JsonObject();
        arrayObj.setValue(array);
        assertTrue("JsonObject created from a List should report isArray() == true", arrayObj.isArray());

        // JSON object representation
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        JsonObject mapObj = new JsonObject();
        mapObj.setValue(map);
        assertFalse("JsonObject created from a Map should report isArray() == false", mapObj.isArray());

        // Primitive value representation
        JsonObject intObj = new JsonObject();
        intObj.setValue(42);
        assertFalse("JsonObject created from a primitive should report isArray() == false", intObj.isArray());

        // Null value representation
        JsonObject nullObj = new JsonObject();
        nullObj.setValue(null);
        assertFalse("JsonObject created from null should report isArray() == false", nullObj.isArray());
    }
}
