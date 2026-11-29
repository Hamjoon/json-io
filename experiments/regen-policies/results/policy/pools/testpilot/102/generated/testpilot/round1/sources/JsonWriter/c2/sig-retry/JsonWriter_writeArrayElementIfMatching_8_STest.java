package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_STest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // ---------- matching case ----------
        ByteArrayOutputStream outMatch = new ByteArrayOutputStream();
        JsonWriter jsonWriterMatch = new JsonWriter(outMatch);
        boolean matchResult = jsonWriterMatch.writeArrayElementIfMatching(
                Integer.class,
                Integer.valueOf(42),
                false,
                outMatch);

        // The method should report that it wrote the element
        assertTrue("Expected method to return true for matching class", matchResult);
        // The output should contain the JSON representation of the integer (no surrounding quotes)
        assertEquals("42", outMatch.toString(StandardCharsets.UTF_8.name()));

        // ---------- non‑matching case ----------
        ByteArrayOutputStream outNoMatch = new ByteArrayOutputStream();
        JsonWriter jsonWriterNoMatch = new JsonWriter(outNoMatch);
        boolean noMatchResult = jsonWriterNoMatch.writeArrayElementIfMatching(
                String.class,
                Integer.valueOf(42),
                false,
                outNoMatch);

        // The method should report that it did NOT write the element
        assertFalse("Expected method to return false for non‑matching class", noMatchResult);
        // The writer should remain empty because nothing was written
        assertEquals("", outNoMatch.toString(StandardCharsets.UTF_8.name()));
    }
}
