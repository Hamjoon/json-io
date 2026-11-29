package com.cedarsoftware.io;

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
 *
 * The Json‑io library includes type information in its default output.  To keep the
 * test focused on the behaviour of the {@code WriteOptions} we explicitly turn
 * off type information for all serialisations performed in this test.
 */
public class JsonIo_toJson_1_SBDUTest {

    @Test
    public void testToJson() {
        // ------------------------------------------------------------
        // 1) Prepare a deterministic map (LinkedHashMap preserves order)
        // ------------------------------------------------------------
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("int", 42);
        data.put("longNumber", 123456789012345L);
        data.put("text", "hello");

        // ------------------------------------------------------------
        // 2) Serialize with default options (type info disabled) – long should be a number
        // ------------------------------------------------------------
        WriteOptions defaultOptions = new WriteOptionsBuilder()
                .showTypeInfo(false)          // suppress @type metadata
                .build();

        String defaultJson = JsonIo.toJson(data, defaultOptions);
        // Expected JSON (no pretty‑print, no type info)
        String expectedDefault = "{\"int\":42,\"longNumber\":123456789012345,\"text\":\"hello\"}";
        assertEquals("Default serialization should match expected JSON",
                expectedDefault, defaultJson);

        // ------------------------------------------------------------
        // 3) Serialize with WriteOptions that force longs to be written as strings
        // ------------------------------------------------------------
        WriteOptions longAsStringOptions = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .showTypeInfo(false)          // keep output comparable to expected JSON
                .build();

        String longAsStringJson = JsonIo.toJson(data, longAsStringOptions);
        // The long value must now be quoted
        String expectedLongAsString = "{\"int\":42,\"longNumber\":\"123456789012345\",\"text\":\"hello\"}";
        assertEquals("Long values should be quoted when writeLongsAsStrings is true",
                expectedLongAsString, longAsStringJson);

        // ------------------------------------------------------------
        // 4) Serialize with pretty‑print enabled – output should contain newlines/indentation
        // ------------------------------------------------------------
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                .prettyPrint(true)
                .showTypeInfo(false)          // keep output comparable to compact form
                .build();

        String prettyJson = JsonIo.toJson(data, prettyOptions);
        // Verify that pretty‑print produced a multi‑line string
        assertThat("Pretty‑printed JSON should contain line breaks",
                prettyJson, Matchers.containsString("\n"));
        // Verify that the content is still a valid JSON representation of the map
        // (ignore whitespace differences)
        String compactFromPretty = prettyJson.replaceAll("\\s+", "");
        assertEquals("Compact form of pretty JSON must equal default compact JSON",
                expectedDefault, compactFromPretty);
    }
}
