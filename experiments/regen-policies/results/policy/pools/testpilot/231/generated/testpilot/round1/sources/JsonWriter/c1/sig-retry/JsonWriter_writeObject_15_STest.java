package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_writeObject_15_STest {

    @Test
    public void testWriteObject() throws IOException {
        // Arrange: a JsonWriter that writes to an in‑memory ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // Act: write a null object with both flags set to false
        writer.writeObject(null, false, false);
        writer.flush(); // ensure all data is pushed to the ByteArrayOutputStream

        // Assert: the JSON representation of a null reference is the literal "null"
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("null", json);
    }
}
