package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#newLine()}.
 */
public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws Exception {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should contain exactly a newline character
        assertEquals("\n", baos.toString(StandardCharsets.UTF_8.name()));
    }
}
