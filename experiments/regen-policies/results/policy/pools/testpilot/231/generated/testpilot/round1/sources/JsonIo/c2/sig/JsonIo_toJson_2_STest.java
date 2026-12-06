package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code JsonIo.toJson(OutputStream, Object, WriteOptions)} method.
 */
public class JsonIo_toJson_2_STest {

    @Test
    public void testToJson() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a simple map that will be serialized to JSON.
        // ------------------------------------------------------------
        Map<String, Object> data = new HashMap<>();
        data.put("number", 42);
        data.put("text", "hello");

        // ------------------------------------------------------------
        // 2. Serialize using the default (compact) WriteOptions.
        // ------------------------------------------------------------
        ByteArrayOutputStream compactOut = new ByteArrayOutputStream();
        WriteOptions compactOptions = WriteOptions.builder()
                                                   .prettyPrint(false)   // compact output
                                                   .build();

        JsonIo.toJson(compactOut, data, compactOptions);
        String compactJson = compactOut.toString(StandardCharsets.UTF_8.name());

        // The compact JSON should contain the fields without any newline characters.
        assertThat(compactJson, Matchers.allOf(
                Matchers.containsString("\"number\":42"),
                Matchers.containsString("\"text\":\"hello\""),
                Matchers.not(Matchers.containsString("\n"))
        ));

        // ------------------------------------------------------------
        // 3. Serialize the same map using pretty‑print WriteOptions.
        // ------------------------------------------------------------
        ByteArrayOutputStream prettyOut = new ByteArrayOutputStream();
        WriteOptions prettyOptions = WriteOptions.builder()
                                                  .prettyPrint(true)    // pretty output
                                                  .build();

        JsonIo.toJson(prettyOut, data, prettyOptions);
        String prettyJson = prettyOut.toString(StandardCharsets.UTF_8.name());

        // The pretty JSON should contain newline characters and indentation.
        assertThat(prettyJson, Matchers.allOf(
                Matchers.containsString("\n"),
                Matchers.containsString("  \"number\""),
                Matchers.containsString("  \"text\"")
        ));

        // ------------------------------------------------------------
        // 4. Verify that both JSON strings represent the same logical data.
        // ------------------------------------------------------------
        // Remove whitespace to compare the logical content.
        String compactStripped = compactJson.replaceAll("\\s+", "");
        String prettyStripped  = prettyJson.replaceAll("\\s+", "");
        assertEquals(compactStripped, prettyStripped);
    }
}
