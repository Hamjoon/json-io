package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabIn()} method of {@link JsonWriter}.
 * The method is expected to write a line‑feed followed by a number of tab characters
 * that corresponds to the current indentation depth, and then increase that depth.
 */
public class JsonWriter_tabIn_4_STest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange: a stream that captures the output
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(sink);

        // Act: invoke tabIn() twice
        jsonWriter.tabIn();   // first level of indentation
        jsonWriter.tabIn();   // second level of indentation

        // Assert: the captured output should contain a newline + 1 tab,
        // followed by a newline + 2 tabs.
        String actual = sink.toString(StandardCharsets.UTF_8.name());
        String expected = "\n\t\n\t\t";
        assertEquals("JsonWriter.tabIn() should emit the correct indentation sequence",
                     expected, actual);
    }
}
