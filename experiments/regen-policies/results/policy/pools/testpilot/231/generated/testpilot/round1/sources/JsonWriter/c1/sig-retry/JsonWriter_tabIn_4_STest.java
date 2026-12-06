package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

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
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(sink);
        // The JsonWriter API in this version exposes the indent setter as setIndentString.
        writer.setIndentString("  "); // two spaces per level

        // Act – first indentation level.
        writer.tabIn();

        // Assert – after the first call we expect a newline plus one indent block.
        assertEquals("\n  ", sink.toString(StandardCharsets.UTF_8.name()));

        // Act – second indentation level.
        writer.tabIn();

        // Assert – after the second call we expect another newline plus two indent blocks.
        assertEquals("\n  \n    ", sink.toString(StandardCharsets.UTF_8.name()));
    }
}
