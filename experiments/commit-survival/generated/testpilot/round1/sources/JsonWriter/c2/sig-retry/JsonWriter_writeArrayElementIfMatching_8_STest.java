package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_STest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // JsonWriter does not have a no‑arg constructor; use the constructor that accepts an OutputStream.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        // ---------- matching case ----------
        Writer out = new StringWriter();
        boolean written = jsonWriter.writeArrayElementIfMatching(Integer.class,
                                                                Integer.valueOf(42),
                                                                false,
                                                                out);
        assertTrue("Expected method to report that it wrote the element", written);
        assertEquals("42", out.toString());

        // ---------- non‑matching case ----------
        out = new StringWriter(); // fresh writer
        written = jsonWriter.writeArrayElementIfMatching(String.class,
                                                         Integer.valueOf(42),
                                                         false,
                                                         out);
        assertFalse("Expected method to report that it did NOT write the element", written);
        assertEquals("Writer should remain empty when element does not match", "", out.toString());

        // ---------- null element case ----------
        out = new StringWriter(); // fresh writer
        written = jsonWriter.writeArrayElementIfMatching(Object.class,
                                                         null,
                                                         false,
                                                         out);
        assertTrue("Null values should be written as the literal 'null'", written);
        assertEquals("null", out.toString());
    }
}
