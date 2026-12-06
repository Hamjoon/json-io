package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabIn()} method of {@link JsonWriter}.
 */
public class JsonWriter_tabIn_4_SBTest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: invoke the method under test
        jsonWriter.tabIn();

        // Assert: the writer should have written a single tab character
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("\t", result);
    }
}
