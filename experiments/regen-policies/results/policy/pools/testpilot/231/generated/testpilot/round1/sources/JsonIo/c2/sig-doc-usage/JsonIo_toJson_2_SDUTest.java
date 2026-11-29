package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SDUTest {

    @Test
    public void testToJson() throws IOException {
        // -----------------------------------------------------------------
        // 1) Verify that prettyPrint option inserts line‑breaks into the output
        // -----------------------------------------------------------------
        Map<String, Integer> data = new LinkedHashMap<>();
        data.put("a", 1);
        data.put("b", 2);

        WriteOptions prettyOpts = new WriteOptionsBuilder()
                .prettyPrint(true)          // enable pretty printing
                .build();

        ByteArrayOutputStream prettyOut = new ByteArrayOutputStream();
        JsonIo.toJson(prettyOut, data, prettyOpts);
        String prettyJson = prettyOut.toString("UTF-8");

        // The pretty‑printed JSON must contain at least one newline character.
        assertTrue("Pretty printed JSON should contain line breaks", prettyJson.contains("\n"));

        // -----------------------------------------------------------------
        // 2) Verify that the default (non‑pretty) output does NOT contain line‑breaks
        // -----------------------------------------------------------------
        ByteArrayOutputStream compactOut = new ByteArrayOutputStream();
        JsonIo.toJson(compactOut, data, null);   // null → default options (no pretty print)
        String compactJson = compactOut.toString("UTF-8");

        // The compact JSON should not contain any newline characters.
        assertFalse("Compact JSON should not contain line breaks", compactJson.contains("\n"));

        // -----------------------------------------------------------------
        // 3) Verify that closeStream(false) allows multiple writes to the same stream
        // -----------------------------------------------------------------
        WriteOptions multiWriteOpts = new WriteOptionsBuilder()
                .closeStream(false)          // keep the stream open after each write
                .build();

        ByteArrayOutputStream multiOut = new ByteArrayOutputStream();
        JsonIo.toJson(multiOut, data, multiWriteOpts); // first object
        JsonIo.toJson(multiOut, data, multiWriteOpts); // second object

        String multiJson = multiOut.toString("UTF-8");
        // Expected result is two compact JSON objects concatenated directly.
        String expected = compactJson + compactJson;
        assertEquals("When closeStream is false, multiple objects should be written sequentially",
                expected, multiJson);
    }
}
