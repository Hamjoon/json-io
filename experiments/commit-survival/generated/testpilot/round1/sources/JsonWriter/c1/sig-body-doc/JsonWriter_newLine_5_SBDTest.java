package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBDTest {

    @Test
    public void testNewLine() throws Exception {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should contain exactly one newline character
        String output = stringWriter.toString();
        assertEquals("JsonWriter.newLine() should write a single newline character", "\n", output);
    }
}
