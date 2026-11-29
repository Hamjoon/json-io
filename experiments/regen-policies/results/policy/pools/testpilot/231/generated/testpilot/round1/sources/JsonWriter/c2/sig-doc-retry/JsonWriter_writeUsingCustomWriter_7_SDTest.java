package com.cedarsoftware.io;

import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SDTest {

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // a simple class that will have a custom writer
        class Dummy {}

        // custom writer that writes a known JSON fragment
        JsonWriter.CustomWriter customWriter = (obj, showType, output) -> {
            output.write("{\"custom\":true}");
        };

        // register the custom writer for Dummy.class
        JsonWriter.addCustomWriter(Dummy.class, customWriter);

        // ----- Act & Assert: custom writer is invoked -----------------------
        StringWriter withCustom = new StringWriter();
        Dummy dummy = new Dummy();

        boolean written = JsonWriter.writeUsingCustomWriter(dummy, false, withCustom);

        assertTrue("Custom writer should have been used and return true", written);
        assertEquals("Custom writer should write the expected JSON fragment",
                "{\"custom\":true}", withCustom.toString());

        // ----- Act & Assert: no custom writer for unrelated type -------------
        StringWriter withoutCustom = new StringWriter();
        String plainString = "just a string";

        boolean notWritten = JsonWriter.writeUsingCustomWriter(plainString, false, withoutCustom);

        assertFalse("No custom writer exists for String, should return false", notWritten);
        assertEquals("Output should remain empty when no custom writer is used",
                "", withoutCustom.toString());

        // ----- Cleanup --------------------------------------------------------
        // Remove the custom writer to avoid side‑effects on other tests.
        // If the library does not provide a removal method, ignore any exception.
        try {
            JsonWriter.removeCustomWriter(Dummy.class);
        } catch (Throwable ignored) {
            // cleanup is best‑effort
        }
    }
}
