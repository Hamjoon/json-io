package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link JsonWriter#newLine()} method.
 */
public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should contain exactly one line‑separator character.
        // JsonWriter uses a plain '\n' regardless of the platform.
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("\n", output);
    }
}
