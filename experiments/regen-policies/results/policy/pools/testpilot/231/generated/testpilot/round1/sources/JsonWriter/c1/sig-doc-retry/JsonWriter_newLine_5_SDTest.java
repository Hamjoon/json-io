package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: invoke newLine once
        jsonWriter.newLine();

        // Assert: the underlying writer should contain exactly one newline character
        assertEquals("\n", baos.toString(StandardCharsets.UTF_8.name()));

        // Act: write some text, then another newline
        jsonWriter.write("test");
        jsonWriter.newLine();

        // Assert: the output should now be "\ntest\n"
        assertEquals("\ntest\n", baos.toString(StandardCharsets.UTF_8.name()));

        // Act: call newLine a third time without writing anything else
        jsonWriter.newLine();

        // Assert: three newline characters should be present at the end
        assertEquals("\ntest\n\n", baos.toString(StandardCharsets.UTF_8.name()));
    }
}
