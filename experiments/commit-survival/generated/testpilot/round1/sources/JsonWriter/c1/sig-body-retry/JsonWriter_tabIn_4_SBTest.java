package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SBTest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(sink);

        // Act: invoke the method under test
        writer.tabIn();

        // Assert: the writer should have written exactly one tab character
        String result = sink.toString(StandardCharsets.UTF_8.name());
        assertEquals("\t", result);
    }
}
