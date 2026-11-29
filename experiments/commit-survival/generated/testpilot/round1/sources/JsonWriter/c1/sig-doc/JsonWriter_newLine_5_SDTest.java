package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#newLine()}.
 */
public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws Exception {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should contain exactly a newline character
        assertEquals("\n", stringWriter.toString());
    }
}
