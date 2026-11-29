package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabIn()} method of {@link JsonWriter}.
 * The method should write a line‑feed followed by the current indentation
 * string repeated for the new indentation level.
 */
public class JsonWriter_tabIn_4_STest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange – a writer that captures the output and a JsonWriter with a known indent string.
        StringWriter sink = new StringWriter();
        JsonWriter writer = new JsonWriter(sink);
        writer.setIndent("  "); // two spaces per level

        // Act – first indentation level.
        writer.tabIn();

        // Assert – after the first call we expect a newline plus one indent block.
        assertEquals("\n  ", sink.toString());

        // Act – second indentation level.
        writer.tabIn();

        // Assert – after the second call we expect another newline plus two indent blocks.
        assertEquals("\n  \n    ", sink.toString());
    }
}
