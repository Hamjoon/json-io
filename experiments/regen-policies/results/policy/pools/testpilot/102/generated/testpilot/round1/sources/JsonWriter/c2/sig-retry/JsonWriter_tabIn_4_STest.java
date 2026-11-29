package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_STest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: invoke tabIn() twice
        jsonWriter.tabIn(); // first level of indentation
        jsonWriter.tabIn(); // second level of indentation

        // Convert the captured bytes to a String (UTF‑8 is the default charset used by JsonWriter)
        String actual = new String(baos.toByteArray(), StandardCharsets.UTF_8);

        // Assert: the writer should have produced a newline followed by tabs.
        // JsonWriter uses a single TAB character ('\t') per indentation level.
        // After the first call we expect "\n\t"
        // After the second call we expect "\n\t\t"
        // The combined output therefore is "\n\t\n\t\t"
        String expected = "\n\t\n\t\t";
        assertEquals("JsonWriter.tabIn() should write a newline and the correct number of tabs",
                     expected, actual);
    }
}
