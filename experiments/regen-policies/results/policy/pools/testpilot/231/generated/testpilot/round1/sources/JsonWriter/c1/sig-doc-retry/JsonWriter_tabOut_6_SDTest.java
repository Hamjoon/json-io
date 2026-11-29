package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: a writer that writes to a ByteArrayOutputStream so we can inspect the output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Act: increase indentation once (tabIn writes a newline + a tab),
        // then decrease it (tabOut should write a newline with no tabs)
        writer.tabIn();   // tabCount becomes 1, output: "\n\t"
        writer.tabOut();  // tabCount returns to 0, output: "\n"

        // Convert the captured bytes to a String using UTF‑8 (the default charset used by JsonWriter)
        String actual = baos.toString(StandardCharsets.UTF_8.name());

        // Assert: the combined output must be a newline, a tab, then another newline
        String expected = System.lineSeparator() + "\t" + System.lineSeparator();
        assertEquals(
                "JsonWriter.tabOut should correctly outdent and emit a newline with the proper indentation",
                expected,
                actual);
    }
}
