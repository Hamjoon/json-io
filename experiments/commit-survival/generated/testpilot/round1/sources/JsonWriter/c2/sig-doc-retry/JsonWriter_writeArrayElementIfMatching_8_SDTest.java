package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_SDTest {

    // Simple POJO used for custom‑writer registration
    public static class MyClass {
        // no fields needed
    }

    @Test
    public void testWriteArrayElementIfMatching() throws IOException {
        // -------------------------------------------------
        // 1️⃣  Positive case – a custom writer is registered
        // -------------------------------------------------
        // JsonWriter does not have a no‑arg constructor; use a dummy OutputStream.
        JsonWriter writerWithCustom = new JsonWriter(new ByteArrayOutputStream());

        // Register a custom writer for MyClass that writes a fixed JSON token.
        // In the current json‑io version the functional interface is named
        // JsonWriter.CustomWriterAdapter.
        writerWithCustom.addCustomWriter(MyClass.class, new JsonWriter.CustomWriterAdapter() {
            @Override
            public void write(Object o, Writer output, JsonWriter jsonWriter) throws IOException {
                output.write("\"mycustom\"");
            }
        });

        StringWriter outPositive = new StringWriter();
        boolean writtenPositive = writerWithCustom.writeArrayElementIfMatching(
                MyClass.class,               // array component class
                new MyClass(),               // instance to write
                false,                       // showType flag (irrelevant for custom writer)
                outPositive);                // destination writer

        assertTrue("Custom writer should have been invoked and returned true", writtenPositive);
        assertEquals("Custom writer should have written the expected token",
                "\"mycustom\"", outPositive.toString());

        // -------------------------------------------------
        // 2️⃣  Negative case – no custom writer for the type
        // -------------------------------------------------
        JsonWriter writerWithoutCustom = new JsonWriter(new ByteArrayOutputStream()); // fresh writer, no registrations

        StringWriter outNegative = new StringWriter();
        boolean writtenNegative = writerWithoutCustom.writeArrayElementIfMatching(
                String.class,                // array component class with no custom writer
                "plain string",              // instance to write
                false,
                outNegative);

        assertFalse("When no custom writer matches, method should return false", writtenNegative);
        assertEquals("No output should be produced when no custom writer matches",
                "", outNegative.toString());
    }
}
