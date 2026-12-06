package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_write_10_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Test writing a simple primitive value
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(5);
        writer.flush();                     // ensure all bytes are written
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("5", json);

        // Test writing a null reference
        baos = new ByteArrayOutputStream();
        writer = new JsonWriter(baos);
        writer.write(null);
        writer.flush();
        json = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("null", json);
    }
}
