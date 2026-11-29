package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#newLine()}.
 */
public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a StringWriter to capture output
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: write a newline, then some text, then another newline
        jsonWriter.newLine();               // first newline
        jsonWriter.write("test");           // some content
        jsonWriter.newLine();               // second newline

        // Flush to ensure all data is written to the underlying StringWriter
        jsonWriter.flush();

        // Assert: the captured string should contain exactly "\n" before and after "test"
        String expected = "\n" + "test" + "\n";
        assertEquals("JsonWriter should insert a newline character when newLine() is called", 
                     expected, stringWriter.toString());
    }
}
