package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests the {@code putAll(Map<?, ?>)} method of {@link JsonObject}.
 */
public class JsonObject_putAll_20_SBTest {

    @Test
    public void testPutAll() {
        // Create a spy so we can verify that put(...) is invoked for each entry.
        JsonObject json = Mockito.spy(new JsonObject());

        // Prepare a deterministic map (LinkedHashMap preserves insertion order).
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("first", 10);
        source.put("second", 20);
        source.put("third", 30);

        // Call the method under test.
        json.putAll(source);

        // Verify that JsonObject.put(...) was called exactly once for each entry.
        Mockito.verify(json).put("first", 10);
        Mockito.verify(json).put("second", 20);
        Mockito.verify(json).put("third", 30);
        Mockito.verify(json, Mockito.times(3)).put(Mockito.any(), Mockito.any());

        // Verify that the entries are actually stored in the JsonObject.
        assertEquals(Integer.valueOf(10), json.get("first"));
        assertEquals(Integer.valueOf(20), json.get("second"));
        assertEquals(Integer.valueOf(30), json.get("third"));
        // The size should match the number of inserted entries.
        assertEquals(3, json.size());
    }
}
