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

        // Act & Assert: first call to newLine() should add a single newline character
        jsonWriter.newLine();
        assertEquals("\n", stringWriter.toString());

        // Act & Assert: a second call should append another newline, resulting in two in total
        jsonWriter.newLine();
        assertEquals("\n\n", stringWriter.toString());
    }
}
