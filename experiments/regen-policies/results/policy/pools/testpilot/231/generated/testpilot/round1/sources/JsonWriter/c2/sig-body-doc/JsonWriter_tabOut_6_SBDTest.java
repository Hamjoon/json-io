package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code tabOut()} method of {@link JsonWriter}.
 * The method should decrease the indentation level and write the appropriate
 * newline/spacing to the underlying writer.
 */
public class JsonWriter_tabOut_6_SBDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange – a JsonWriter that pretty‑prints to a StringWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter writer = new JsonWriter(stringWriter, true); // prettyPrint = true

        // Act – increase indentation once, then decrease it
        writer.tabIn();   // indent = 1  → writes "\n    "
        writer.tabOut();  // indent = 0  → writes "\n"

        // Assert – the output should contain a newline, four spaces, then another newline
        String expected = "\n    \n";
        assertEquals("tabOut() should write a newline with no indentation after a previous tabIn()", 
                     expected, stringWriter.toString());
    }
}
