package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws Exception {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke the method under test
        jsonWriter.newLine();
        jsonWriter.flush(); // ensure any buffered data is written out

        // Assert: the writer should contain exactly a newline character ('\n')
        assertEquals("\n", stringWriter.toString());
    }
}
