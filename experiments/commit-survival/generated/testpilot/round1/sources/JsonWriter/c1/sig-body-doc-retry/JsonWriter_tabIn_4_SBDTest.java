package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SBDTest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // JsonWriter has a public constructor that accepts an OutputStream.
        JsonWriter jsonWriter = new JsonWriter(outputStream);

        // Act: invoke the method under test
        jsonWriter.tabIn();

        // Assert: the writer should contain exactly one tab character.
        String output = outputStream.toString(StandardCharsets.UTF_8.name());
        assertEquals("The output should be a single tab character", "\t", output);
    }
}
