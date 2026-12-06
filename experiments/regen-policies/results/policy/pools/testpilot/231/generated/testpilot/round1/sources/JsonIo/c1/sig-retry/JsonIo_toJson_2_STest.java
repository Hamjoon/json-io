package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests the {@code JsonIo.toJson(OutputStream, Object, WriteOptions)} method.
 */
public class JsonIo_toJson_2_STest {

    @Test
    public void testToJson() throws IOException {
        // Arrange – a deterministic map so we can predict the JSON order
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", "text");

        // Use the default WriteOptions (no special configuration)
        WriteOptions options = new WriteOptions();   // <-- fixed: use constructor instead of builder()

        // Act – serialize to a byte array output stream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonIo.toJson(out, source, options);
        String json = out.toString("UTF-8");

        // Assert – the JSON must contain the expected key/value pairs and the type metadata
        assertThat(json, Matchers.allOf(
                Matchers.containsString("\"@type\":\"java.util.LinkedHashMap\""),
                Matchers.containsString("\"a\":1"),
                Matchers.containsString("\"b\":\"text\"")
        ));

        // Additionally, verify that the JSON is syntactically valid by attempting a round‑trip
        Object roundTrip = JsonIo.toObject(json);   // <-- fixed: use the overload without Class argument
        assertEquals(source, roundTrip);
    }
}
