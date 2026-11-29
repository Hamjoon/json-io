package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_SBTest {

    @Test
    public void testToJson() {
        // Build a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("num", 42);
        map.put("text", "hello");

        // -----------------------------------------------------------------
        // 1. Default WriteOptions (no pretty‑print)
        // -----------------------------------------------------------------
        // Use the builder with no customisation to obtain the default options.
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(map, defaultOptions);

        // Json‑io always writes type information for non‑primitive objects.
        assertThat(json, Matchers.containsString("@type"));
        // Verify that the fields are present and correctly rendered.
        assertThat(json, Matchers.containsString("\"num\":42"));
        assertThat(json, Matchers.containsString("\"text\":\"hello\""));
        // Default output should be a single line (no newline characters).
        assertFalse("Default JSON should not contain line breaks", json.contains("\n"));

        // -----------------------------------------------------------------
        // 2. Pretty‑print enabled via WriteOptionsBuilder
        // -----------------------------------------------------------------
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                                         .prettyPrint(true)
                                         .build();

        String prettyJson = JsonIo.toJson(map, prettyOptions);

        // Pretty‑printed JSON must contain line breaks.
        assertTrue("Pretty‑printed JSON should contain line breaks", prettyJson.contains("\n"));
        // The content must still be correct (spacing may differ because of pretty‑print).
        assertThat(prettyJson, Matchers.containsString("\"num\": 42"));
        assertThat(prettyJson, Matchers.containsString("\"text\": \"hello\""));
        // Type information must still be present.
        assertThat(prettyJson, Matchers.containsString("@type"));
    }
}
