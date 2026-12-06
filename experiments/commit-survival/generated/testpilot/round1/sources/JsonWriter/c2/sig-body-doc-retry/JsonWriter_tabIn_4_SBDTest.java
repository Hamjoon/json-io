package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabIn()} method of {@link JsonWriter}.
 * The method is expected to write a single tab character to the underlying writer.
 */
public class JsonWriter_tabIn_4_SBDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream capture = new ByteArrayOutputStream();

        // JsonWriter has a public constructor that accepts an OutputStream
        JsonWriter writer = new JsonWriter(capture);

        // Act: invoke the method under test
        writer.tabIn();

        // Assert: exactly one tab character should have been written
        assertEquals("\t", capture.toString(StandardCharsets.UTF_8.name()));
    }
}
