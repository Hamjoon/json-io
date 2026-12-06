package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_STest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke tabIn() twice
        jsonWriter.tabIn(); // first level of indentation
        jsonWriter.tabIn(); // second level of indentation

        // Assert: the writer should have produced a newline followed by tabs.
        // JsonWriter uses a single TAB character ('\t') per indentation level.
        // After the first call we expect "\n\t"
        // After the second call we expect "\n\t\t"
        // The combined output therefore is "\n\t\n\t\t"
        String expected = "\n\t\n\t\t";
        assertEquals("JsonWriter.tabIn() should write a newline and the correct number of tabs",
                     expected, stringWriter.toString());
    }
}
