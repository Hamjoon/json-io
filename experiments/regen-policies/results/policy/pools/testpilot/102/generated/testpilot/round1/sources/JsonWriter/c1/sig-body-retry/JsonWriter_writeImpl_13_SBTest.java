package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class JsonWriter_writeImpl_13_SBTest {

    @Test
    public void testWriteImpl() throws Exception {
        // 1️⃣  Security‑related types must be written as the literal "null"
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(out1);
        writer1.writeImpl(new ProcessBuilder(), false);
        assertEquals("null", out1.toString(StandardCharsets.UTF_8.name()));

        // 2️⃣  Normal scalar values are written as their JSON representation
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(out2);
        writer2.writeImpl(123, false);
        assertEquals("123", out2.toString(StandardCharsets.UTF_8.name()));

        // 3️⃣  Collections are rendered as JSON arrays
        ByteArrayOutputStream out3 = new ByteArrayOutputStream();
        JsonWriter writer3 = new JsonWriter(out3);
        List<String> list = Arrays.asList("a", "b");
        writer3.writeImpl(list, false);
        assertEquals("[\"a\",\"b\"]", out3.toString(StandardCharsets.UTF_8.name()));
    }
}
