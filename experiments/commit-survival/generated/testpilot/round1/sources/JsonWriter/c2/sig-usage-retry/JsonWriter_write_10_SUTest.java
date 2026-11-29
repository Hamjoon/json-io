package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SUTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("num", 123);
        data.put("str", "abc");
        data.put("bool", true);

        // Act: serialize the map to JSON using an instance of JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);
        jsonWriter.write(data);
        String json = stringWriter.toString();

        // Assert: the JSON string contains the expected key/value pairs.
        // We do not assert the exact ordering of type metadata because JsonWriter may
        // include type information depending on configuration. We only verify that the
        // logical content is present.
        assertNotNull("JsonWriter.write should not return null", json);
        assertThat(json, Matchers.containsString("\"num\":123"));
        assertThat(json, Matchers.containsString("\"str\":\"abc\""));
        assertThat(json, Matchers.containsString("\"bool\":true"));
    }
}
