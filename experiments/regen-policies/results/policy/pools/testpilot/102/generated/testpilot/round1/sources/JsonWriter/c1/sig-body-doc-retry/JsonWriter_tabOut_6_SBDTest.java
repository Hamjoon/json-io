package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SBDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Act: increase indentation twice, then call tabOut once.
        // tabIn() only changes the internal indentation level; it does not write anything.
        writer.tabIn();   // level = 1
        writer.tabIn();   // level = 2
        writer.tabOut();  // level = 1 and writes indentation for the new level

        // Assert: after the sequence above the writer should have written exactly one
        // indentation block (the default is 4 spaces per level in JsonWriter).
        String expectedIndent = "    "; // 4 spaces
        String actual = out.toString(StandardCharsets.UTF_8.name());

        assertEquals(
                "JsonWriter.tabOut() should write a single indentation block after decreasing the level",
                expectedIndent,
                actual
        );
    }
}
