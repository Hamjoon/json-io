package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SBDUTest {

    /** Simple POJO used for serialization tests. */
    public static class Simple {
        public int a = 5;
        public String b = "test";
        // No‑arg constructor required by JsonWriter
        public Simple() {}
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange – create a JsonWriter that writes to an in‑memory buffer
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        Simple obj = new Simple();

        // Act – serialize the object
        writer.write(obj);
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert – JSON contains the expected fields and values
        assertThat("JSON output should contain field \"a\" with value 5",
                json, Matchers.containsString("\"a\":5"));
        assertThat("JSON output should contain field \"b\" with value \"test\"",
                json, Matchers.containsString("\"b\":\"test\""));
        // The output should be a JSON object (starts with '{' and ends with '}')
        assertTrue("JSON should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json.trim().endsWith("}"));

        // Additional sanity check – writer can be reused after a write
        out.reset();                     // clear the buffer for the next write
        writer.write(new Simple());      // reuse the same writer instance
        String secondJson = out.toString(StandardCharsets.UTF_8.name());

        assertThat("Second write should produce a JSON string containing the same fields",
                secondJson, Matchers.allOf(
                        Matchers.containsString("\"a\":5"),
                        Matchers.containsString("\"b\":\"test\"")));
    }
}
