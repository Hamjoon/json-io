package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonObject_isCollection_4_STest {

    @Test
    public void testIsCollection() {
        // A JsonObject created from a List should report true for isCollection()
        List<Integer> list = new ArrayList<>();
        list.add(42);
        JsonObject listObject = new JsonObject(list);
        assertTrue("JsonObject wrapping a List must be identified as a collection", listObject.isCollection());

        // A JsonObject created from a Map should report false for isCollection()
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        JsonObject mapObject = new JsonObject(map);
        assertFalse("JsonObject wrapping a Map must not be identified as a collection", mapObject.isCollection());
    }
}
