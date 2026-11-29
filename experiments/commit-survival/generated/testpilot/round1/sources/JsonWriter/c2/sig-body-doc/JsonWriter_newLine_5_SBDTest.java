package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should have written exactly a newline character.
        // The implementation of newLine() delegates to tab(out, 0) which, for depth 0,
        // writes only a line‑feed character.
        assertEquals("\n", stringWriter.toString());
    }
}
