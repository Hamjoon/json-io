package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

public class JsonObject_putAll_18_SBTest {

    @Test
    public void testPutAll() {
        // Create a spy so we can verify internal calls to put(...)
        JsonObject json = Mockito.spy(new JsonObject());

        // Existing entry that will be overwritten by the map
        json.put("a", 1);

        // Prepare a map with several entries, including one that overwrites "a"
        Map<String, Integer> map = new HashMap<>();
        map.put("b", 2);
        map.put("c", 3);
        map.put("a", 10); // should replace the original value for key "a"

        // Invoke the method under test
        json.putAll(map);

        // Verify that the JsonObject now contains exactly the entries from the map
        assertEquals(3, json.size());
        assertEquals(Integer.valueOf(10), json.get("a"));
        assertEquals(Integer.valueOf(2),  json.get("b"));
        assertEquals(Integer.valueOf(3),  json.get("c"));

        // Verify that put(...) was called once for each entry in the supplied map
        Mockito.verify(json, Mockito.times(1)).put("b", 2);
        Mockito.verify(json, Mockito.times(1)).put("c", 3);
        Mockito.verify(json, Mockito.times(1)).put("a", 10);
    }
}
