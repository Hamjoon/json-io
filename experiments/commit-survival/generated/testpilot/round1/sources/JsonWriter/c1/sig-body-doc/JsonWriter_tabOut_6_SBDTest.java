package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabOut()} method of {@link JsonWriter}.
 * The method should decrease the indentation level and write a newline
 * followed by the appropriate number of spaces (four per level).
 */
public class JsonWriter_tabOut_6_SBDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: a writer that writes to an in‑memory buffer
        StringWriter buffer = new StringWriter();
        JsonWriter writer = new JsonWriter(buffer);

        // Act: increase indentation once, then decrease it
        writer.tabIn();   // indent level becomes 1 → writes "\n    "
        writer.tabOut();  // indent level becomes 0 → writes "\n"

        // Assert: the buffer contains exactly the expected characters
        // Expected sequence: newline, four spaces (from tabIn), newline (from tabOut)
        assertEquals("\n    \n", buffer.toString());
    }
}
