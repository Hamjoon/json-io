package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke newLine once
        jsonWriter.newLine();

        // Assert: the underlying writer should contain exactly one newline character
        assertEquals("\n", stringWriter.toString());

        // Act: write some text, then another newline
        jsonWriter.write("test");
        jsonWriter.newLine();

        // Assert: the output should now be "test\n"
        assertEquals("\ntest\n", stringWriter.toString());

        // Act: call newLine a third time without writing anything else
        jsonWriter.newLine();

        // Assert: three newline characters should be present at the end
        assertEquals("\ntest\n\n", stringWriter.toString());
    }
}
