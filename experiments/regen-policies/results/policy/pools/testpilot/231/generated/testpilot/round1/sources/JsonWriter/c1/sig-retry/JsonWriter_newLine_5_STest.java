package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_STest {

    @Test
    public void testNewLine() throws IOException, NoSuchFieldException, IllegalAccessException {
        // -----------------------------------------------------------------
        // 1) Default depth (0) – newLine should emit only a line‑feed character.
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosZero = new ByteArrayOutputStream();
        JsonWriter writerZero = new JsonWriter(baosZero);
        writerZero.newLine();                     // invoke the method under test
        assertEquals("\n", baosZero.toString(StandardCharsets.UTF_8.name()));

        // -----------------------------------------------------------------
        // 2) Non‑zero depth – newLine should emit a line‑feed followed by
        //    indentation (two spaces per depth level).  We set depth to 2
        //    via reflection to avoid relying on internal APIs.
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosDepth = new ByteArrayOutputStream();
        JsonWriter writerDepth = new JsonWriter(baosDepth);

        // JsonWriter stores its current nesting depth in a private field named "depth".
        Field depthField = JsonWriter.class.getDeclaredField("depth");
        depthField.setAccessible(true);
        depthField.setInt(writerDepth, 2);

        writerDepth.newLine();

        // Expected: newline + 2 * 2 spaces = "\n    "
        assertEquals("\n    ", baosDepth.toString(StandardCharsets.UTF_8.name()));
    }
}
