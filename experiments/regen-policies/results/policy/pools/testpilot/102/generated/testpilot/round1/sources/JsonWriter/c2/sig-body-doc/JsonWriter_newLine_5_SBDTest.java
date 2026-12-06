package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: create a JsonWriter that writes to a StringWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Pre‑condition: the underlying buffer should be empty
        assertEquals("Pre‑condition failed: buffer not empty", "", stringWriter.toString());

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: a single newline character should have been appended
        assertEquals("newLine() should append a newline character", "\n", stringWriter.toString());
    }
}
