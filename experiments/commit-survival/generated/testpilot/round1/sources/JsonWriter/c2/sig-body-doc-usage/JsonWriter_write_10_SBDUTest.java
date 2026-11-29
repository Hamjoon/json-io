package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SBDUTest {

    /** Simple POJO used for serialization tests. */
    public static class Simple {
        public int a = 5;
        public String b = "test";
        // No-arg constructor required by JsonWriter
        public Simple() {}
    }

    @Test
    public void testWrite() {
        // Arrange – create a JsonWriter and a test object
        JsonWriter writer = new JsonWriter();
        Simple obj = new Simple();

        // Act – serialize the object
        writer.write(obj);
        String json = writer.toString();

        // Assert – JSON contains the expected fields and values
        assertThat("JSON output should contain field \"a\" with value 5",
                json, Matchers.containsString("\"a\":5"));
        assertThat("JSON output should contain field \"b\" with value \"test\"",
                json, Matchers.containsString("\"b\":\"test\""));
        // The output should be a JSON object (starts with '{' and ends with '}')
        assertTrue("JSON should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json.trim().endsWith("}"));

        // Additional sanity check – writer can be reused after a write
        writer.write(new Simple());
        String secondJson = writer.toString();
        assertThat("Second write should produce a JSON string containing the same fields",
                secondJson, Matchers.allOf(
                        Matchers.containsString("\"a\":5"),
                        Matchers.containsString("\"b\":\"test\"")));
    }
}
