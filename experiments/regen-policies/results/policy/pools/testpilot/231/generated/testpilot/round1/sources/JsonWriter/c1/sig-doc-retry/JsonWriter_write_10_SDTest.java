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
public class JsonWriter_write_10_SDTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a simple map that will be serialized to JSON.
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Act: serialize the map using JsonWriter.write(Object).
        JsonWriter writer = new JsonWriter();
        writer.write(map);
        String json = writer.toString();

        // Assert: the result should not be null or empty.
        assertNotNull("JsonWriter.write returned null", json);
        assertFalse("JsonWriter.write returned an empty string", json.isEmpty());

        // The JSON output from json‑io includes type metadata, but it must contain the key/value pairs.
        // Verify that both entries appear in the JSON string.
        assertThat(json, Matchers.containsString("\"a\":1"));
        assertThat(json, Matchers.containsString("\"b\":2"));

        // Verify that the JSON contains the type hint for a HashMap (json‑io adds "@type").
        assertThat(json, Matchers.containsString("@type"));
        assertThat(json, Matchers.containsString("java.util.HashMap"));
    }
}
