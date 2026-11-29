package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_2_SBDUTest {

    @Test
    public void testToJson() throws Exception {
        // -------------------------------------------------
        // 1. Default WriteOptions (closeStream = true)
        // -------------------------------------------------
        ByteArrayOutputStream defaultStream = Mockito.spy(new ByteArrayOutputStream());
        Map<String, Integer> payload = new HashMap<>();
        payload.put("value", 123);

        // null WriteOptions -> defaults are used (closeStream = true)
        JsonIo.toJson(defaultStream, payload, null);

        // Verify that the stream was closed by JsonIo
        Mockito.verify(defaultStream, Mockito.times(1)).close();

        // Verify JSON content (compact, no pretty‑print)
        String compactJson = defaultStream.toString(StandardCharsets.UTF_8.name());

        // JsonIo adds type information by default
        assertThat(compactJson, containsString("\"@type\":\"HashMap\""));
        assertThat(compactJson, containsString("\"@type\":\"Integer\""));
        // the actual integer value is stored under the "value" field of the Integer wrapper
        assertThat(compactJson, containsString("\"value\":123"));
        // compact output must not contain a line‑break
        assertThat(compactJson, not(containsString("\n")));

        // -------------------------------------------------
        // 2. Custom WriteOptions (closeStream = false, prettyPrint = true)
        // -------------------------------------------------
        ByteArrayOutputStream customStream = Mockito.spy(new ByteArrayOutputStream());
        WriteOptions options = new WriteOptionsBuilder()
                .closeStream(false)
                .prettyPrint(true)
                .build();

        JsonIo.toJson(customStream, payload, options);

        // Verify that the stream was NOT closed
        Mockito.verify(customStream, Mockito.never()).close();

        // Verify pretty‑printed JSON (contains newlines and indentation)
        String prettyJson = customStream.toString(StandardCharsets.UTF_8.name());

        // pretty‑print must introduce line breaks
        assertThat(prettyJson, containsString("\n"));
        // it should still contain the type metadata
        assertThat(prettyJson, containsString("\"@type\":\"HashMap\""));
        assertThat(prettyJson, containsString("\"@type\":\"Integer\""));
        // and the integer value with a space before the colon (the default pretty‑print style)
        assertThat(prettyJson, containsString("\"value\" : 123"));
        // the JSON should start with a left brace after optional whitespace
        assertThat(prettyJson.trim().startsWith("{"), is(true));
    }
}
