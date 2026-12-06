package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(java.io.OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SBTest {

    @Test
    public void testToJson() throws Exception {
        // ------------------------------------------------------------
        // 1. Verify normal JSON output and close‑stream behaviour.
        // ------------------------------------------------------------
        Map<String, Integer> data = new LinkedHashMap<>();
        data.put("a", 1);
        data.put("b", 2);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // Use the builder's instance method to set closeStream = true
        WriteOptions options = WriteOptionsBuilder.builder()
                                                  .withCloseStream(true)
                                                  .build();

        // invoke the method under test
        JsonIo.toJson(out, data, options);

        // the JSON written to the stream should be the compact representation
        String json = out.toString("UTF-8");
        assertThat(json, Matchers.is("{\"a\":1,\"b\":2}"));

        // because closeStream == true the underlying stream must be closed.
        // Any further write attempt should throw an IOException.
        try {
            out.write('x');
            fail("Expected IOException because the stream should be closed");
        } catch (IOException ignored) {
            // expected
        }

        // ------------------------------------------------------------
        // 2. Verify that a null OutputStream triggers the expected exception.
        // ------------------------------------------------------------
        try {
            JsonIo.toJson(null, data, null);
            fail("Expected IllegalArgumentException when OutputStream is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("OutputStream cannot be null"));
        }

        // ------------------------------------------------------------
        // 3. Verify that a null WriteOptions falls back to defaults (no close).
        // ------------------------------------------------------------
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        JsonIo.toJson(out2, data, null); // defaults should be used

        // JSON should still be correct
        String json2 = out2.toString("UTF-8");
        assertThat(json2, Matchers.is("{\"a\":1,\"b\":2}"));

        // default options do NOT close the stream, so we can write more data.
        out2.write('x'); // should not throw
        // ensure the extra byte is present
        String finalContent = out2.toString("UTF-8");
        assertThat(finalContent, Matchers.endsWith("x"));
    }
}
