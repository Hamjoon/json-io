package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests the {@link JsonWriter#newLine()} method.
 */
public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should contain exactly one line‑separator character.
        // JsonWriter uses a plain '\n' regardless of the platform.
        assertEquals("\n", stringWriter.toString());
    }
}
