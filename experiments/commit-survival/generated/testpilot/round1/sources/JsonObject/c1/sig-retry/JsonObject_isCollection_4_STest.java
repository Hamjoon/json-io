package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Verifies that {@link JsonObject#isCollection()} correctly distinguishes between
 * collection and map based JSON objects.
 *
 * The original test attempted to use a non‑existent constructor that accepted a
 * value.  {@link JsonObject} only provides a no‑arg constructor, so the value must
 * be supplied via the {@code setValue(Object)} mutator before the object can be
 * inspected.
 */
public class JsonObject_isCollection_4_STest {

    @Test
    public void testIsCollection() {
        // A JsonObject created from a List should report true for isCollection()
        List<Integer> list = new ArrayList<>();
        list.add(42);
        JsonObject listObject = new JsonObject();
        listObject.setValue(list);                     // <-- set the wrapped value
        assertTrue("JsonObject wrapping a List must be identified as a collection",
                listObject.isCollection());

        // A JsonObject created from a Map should report false for isCollection()
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        JsonObject mapObject = new JsonObject();
        mapObject.setValue(map);                       // <-- set the wrapped value
        assertFalse("JsonObject wrapping a Map must not be identified as a collection",
                mapObject.isCollection());
    }
}
