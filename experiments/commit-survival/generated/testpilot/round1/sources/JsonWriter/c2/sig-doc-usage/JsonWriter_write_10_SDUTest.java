package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SDUTest {

    @Test
    public void testWrite() {
        // Arrange: a simple map with a single entry
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");

        // Act: serialize the map to JSON
        String json = JsonWriter.write(map);

        // Assert: the JSON string is not null/empty
        assertNotNull("JsonWriter.write returned null", json);
        assertFalse("JsonWriter.write returned an empty string", json.isEmpty());

        // The default JsonWriter includes type information for non‑primitive objects.
        // Verify that the type metadata and the map entry are present.
        assertThat(json, Matchers.allOf(
                Matchers.containsString("\"@type\":\"java.util.HashMap\""),
                Matchers.containsString("\"key\":\"value\"")
        ));

        // Additionally, ensure the JSON is syntactically valid by checking the outer braces.
        assertTrue("JSON should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json.trim().endsWith("}"));
    }
}
