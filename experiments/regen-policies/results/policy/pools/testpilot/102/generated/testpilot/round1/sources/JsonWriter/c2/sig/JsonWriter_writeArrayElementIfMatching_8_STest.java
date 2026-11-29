package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_STest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        JsonWriter jsonWriter = new JsonWriter();

        // ---------- matching case ----------
        StringWriter writerMatch = new StringWriter();
        boolean matchResult = jsonWriter.writeArrayElementIfMatching(Integer.class,
                                                                    Integer.valueOf(42),
                                                                    false,
                                                                    writerMatch);
        // The method should report that it wrote the element
        assertTrue("Expected method to return true for matching class", matchResult);
        // The output should contain the JSON representation of the integer (no surrounding quotes)
        assertEquals("42", writerMatch.toString());

        // ---------- non‑matching case ----------
        StringWriter writerNoMatch = new StringWriter();
        boolean noMatchResult = jsonWriter.writeArrayElementIfMatching(String.class,
                                                                       Integer.valueOf(42),
                                                                       false,
                                                                       writerNoMatch);
        // The method should report that it did NOT write the element
        assertFalse("Expected method to return false for non‑matching class", noMatchResult);
        // The writer should remain empty because nothing was written
        assertEquals("", writerNoMatch.toString());
    }
}
