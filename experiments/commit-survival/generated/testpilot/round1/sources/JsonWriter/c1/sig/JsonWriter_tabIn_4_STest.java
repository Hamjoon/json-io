package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_tabIn_4_STest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange: a StringWriter to capture the output and a pretty‑printing JsonWriter
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw, true); // prettyPrint = true

        // Act: invoke tabIn twice, which should increase the indentation level each time
        writer.tabIn(); // depth = 1
        writer.tabIn(); // depth = 2

        // Assert: the captured output should contain a newline followed by the correct
        // number of spaces for each indentation level (2 spaces per level in json‑io)
        String expected = "\n  \n    ";
        assertEquals("JsonWriter.tabIn should produce correct indentation", expected, sw.toString());
    }
}
