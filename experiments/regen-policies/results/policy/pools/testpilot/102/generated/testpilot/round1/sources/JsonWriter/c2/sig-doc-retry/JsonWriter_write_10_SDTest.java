package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Fixed test for JsonWriter.write(Object) when writing a null value.
 * The JsonWriter class does not have a no‑arg constructor; it requires an
 * OutputStream (and optionally WriteOptions). This test supplies a
 * ByteArrayOutputStream, writes a null, flushes the writer and then checks
 * that the resulting JSON text is exactly the literal "null".
 */
public class JsonWriter_write_10_SDTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a JsonWriter that writes into a byte array
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Act: write a null value (the simplest case that has a deterministic JSON representation)
        writer.write(null);
        writer.flush(); // ensure all data is pushed to the underlying stream

        // Convert the written bytes to a String using UTF‑8 (the default charset used by JsonWriter)
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: the JSON output for a null reference must be the literal "null"
        assertEquals("null", json);
    }
}
