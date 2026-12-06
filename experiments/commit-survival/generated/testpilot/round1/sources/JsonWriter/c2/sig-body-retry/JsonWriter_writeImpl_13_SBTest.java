package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBTest {

    @Test
    public void testWriteImpl() throws IOException {
        // Use a ByteArrayOutputStream because JsonWriter expects an OutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // 1. Verify that a null value is written as the JSON literal "null"
        writer.writeImpl(null, false);
        assertEquals("null", baos.toString(StandardCharsets.UTF_8.name()));
        baos.reset();

        // 2. Verify that a simple String is written as a quoted JSON string
        writer.writeImpl("hello world", false);
        assertEquals("\"hello world\"", baos.toString(StandardCharsets.UTF_8.name()));
        baos.reset();

        // 3. Verify that a prohibited type (ProcessBuilder) is written as "null"
        writer.writeImpl(new ProcessBuilder(), false);
        assertEquals("null", baos.toString(StandardCharsets.UTF_8.name()));
    }
}
