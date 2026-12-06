package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() throws Exception {
        // JSON that creates a map object (id 2) and then references it a second time (via @ref)
        String json = "{\n" +
                "  \"@type\":\"java.util.ArrayList\",\n" +
                "  \"@id\":1,\n" +
                "  \"@items\":[\n" +
                "    { \"@type\":\"java.util.HashMap\", \"@id\":2, \"@items\":{\"key\":\"value\"} },\n" +
                "    { \"@ref\":2 }\n" +
                "  ]\n" +
                "}";

        // Build a JsonReader with default options and feed it the JSON string.
        ReadOptions options = new ReadOptionsBuilder().build();
        ByteArrayInputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        JsonReader reader = new JsonReader(in, options);

        // Perform deserialization.
        Object result = reader.read();
        assertNotNull("Deserialization should produce a non‑null result", result);

        // Obtain the Resolver that performed the deserialization.
        Resolver resolver = reader.getResolver();
        assertNotNull("Resolver should be available after reading", resolver);

        // Call the method under test.
        Object tracker = resolver.getReferences();
        assertNotNull("ReferenceTracker returned by getReferences() must not be null", tracker);

        // Use reflection to inspect the internal reference‑count map.
        Field mapField = tracker.getClass().getDeclaredField("referenceCount");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> refCountMap = (Map<Integer, Integer>) mapField.get(tracker);

        // The JSON defines two distinct objects (ids 1 and 2).
        assertEquals("There should be two distinct objects tracked", 2, refCountMap.size());

        // The map with id 2 is referenced twice (once directly, once via @ref).
        Integer countForId2 = refCountMap.get(2);
        assertNotNull("Reference count for id 2 must be present", countForId2);
        assertEquals("Object with id 2 should have been referenced twice",
                Integer.valueOf(2), countForId2);
    }
}
