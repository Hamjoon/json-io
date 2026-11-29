package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws IOException {
        // -----------------------------------------------------------------
        // 1) Default depth (0) – newLine should emit only a line‑feed character.
        // -----------------------------------------------------------------
        StringWriter swZero = new StringWriter();
        JsonWriter writerZero = new JsonWriter(swZero);
        writerZero.newLine();                     // invoke the method under test
        assertEquals("\n", swZero.toString());    // JsonWriter always uses '\n' as line separator

        // -----------------------------------------------------------------
        // 2) Non‑zero depth – newLine should emit a line‑feed followed by
        //    indentation (two spaces per depth level).  We set depth to 2
        //    via reflection (Accessor) to avoid relying on internal APIs.
        // -----------------------------------------------------------------
        StringWriter swDepth = new StringWriter();
        JsonWriter writerDepth = new JsonWriter(swDepth);
        // JsonWriter stores its current nesting depth in a private field named "depth".
        Accessor.setFieldValue(writerDepth, "depth", 2);
        writerDepth.newLine();
        // Expected: newline + 2 * 2 spaces = "\n    "
        assertEquals("\n    ", swDepth.toString());
    }
}
