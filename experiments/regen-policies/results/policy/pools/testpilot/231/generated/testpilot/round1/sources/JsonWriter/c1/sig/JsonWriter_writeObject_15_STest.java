package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeObject_15_STest {

    @Test
    public void testWriteObject() throws IOException {
        // Arrange: a JsonWriter that writes to an in‑memory StringWriter
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);

        // Act: write a null object with both flags set to false
        writer.writeObject(null, false, false);
        writer.flush(); // ensure all data is pushed to the StringWriter

        // Assert: the JSON representation of a null reference is the literal "null"
        assertEquals("null", sw.toString());
    }
}
