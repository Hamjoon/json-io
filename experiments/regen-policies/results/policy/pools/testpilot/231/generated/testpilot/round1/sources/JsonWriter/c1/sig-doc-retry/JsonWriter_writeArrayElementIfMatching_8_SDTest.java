package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, java.io.Writer)}.
 */
public class JsonWriter_writeArrayElementIfMatching_8_SDTest {

    // Simple POJO used for custom‑writer testing
    public static class Dummy {}

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – JsonWriter with a custom writer for Dummy
        // -----------------------------------------------------------------
        // JsonWriter does not have a no‑arg constructor; use the OutputStream one.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        // Register a custom writer that simply writes the literal string "dummy".
        jsonWriter.addCustomWriter(Dummy.class,
                (obj, out, jw) -> out.write("\"dummy\""));

        // -----------------------------------------------------------------
        // Act – invoke with a matching class (custom writer should fire)
        // -----------------------------------------------------------------
        StringWriter matchingOut = new StringWriter();
        boolean matchingResult = jsonWriter.writeArrayElementIfMatching(
                Dummy.class, new Dummy(), false, matchingOut);

        // -----------------------------------------------------------------
        // Assert – custom writer was used and method returned true
        // -----------------------------------------------------------------
        assertTrue("Expected custom writer to be applied", matchingResult);
        assertEquals("Custom writer output mismatch", "\"dummy\"", matchingOut.toString());

        // -----------------------------------------------------------------
        // Act – invoke with a non‑matching class (no custom writer)
        // -----------------------------------------------------------------
        StringWriter nonMatchingOut = new StringWriter();
        boolean nonMatchingResult = jsonWriter.writeArrayElementIfMatching(
                String.class, "plain text", false, nonMatchingOut);

        // -----------------------------------------------------------------
        // Assert – nothing was written and method returned false
        // -----------------------------------------------------------------
        assertFalse("Expected no custom writer to be applied", nonMatchingResult);
        assertEquals("Output should be empty when no custom writer matches", "", nonMatchingOut.toString());
    }
}
