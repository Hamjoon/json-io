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
public class JsonWriter_write_10_SBUTest {

    /** Simple POJO used for serialization testing. */
    public static class Simple {
        public int x = 5;
        public String y = "test";
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange
        Simple obj = new Simple();

        // Act
        // JsonWriter does not have a no‑arg constructor; it requires an OutputStream.
        // Use a ByteArrayOutputStream to capture the JSON output.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(obj);
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // Assert
        assertNotNull("Resulting JSON string should not be null", json);
        // The default JsonWriter includes type information using the "@type" key.
        assertThat("JSON should contain type information", json, Matchers.containsString("@type"));
        // Verify that the fields of the POJO are present with correct values.
        assertThat("JSON should contain field x with value 5", json, Matchers.containsString("\"x\":5"));
        assertThat("JSON should contain field y with value \"test\"", json, Matchers.containsString("\"y\":\"test\""));
    }
}
