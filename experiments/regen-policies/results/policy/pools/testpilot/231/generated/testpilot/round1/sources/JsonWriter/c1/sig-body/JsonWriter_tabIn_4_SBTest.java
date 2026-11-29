package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabIn()} method of {@link JsonWriter}.
 * The method is expected to write a single tab character to the underlying writer.
 */
public class JsonWriter_tabIn_4_SBTest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke the method under test
        jsonWriter.tabIn();

        // Assert: exactly one tab character should have been written
        assertEquals("\t", stringWriter.toString());
    }
}
