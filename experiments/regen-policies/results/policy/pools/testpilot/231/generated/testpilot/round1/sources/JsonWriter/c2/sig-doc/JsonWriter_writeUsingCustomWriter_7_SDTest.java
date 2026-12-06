package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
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

        JsonWriter jsonWriter = new JsonWriter();

        // ----- Act & Assert: custom writer is invoked -----------------------
        StringWriter withCustom = new StringWriter();
        Dummy dummy = new Dummy();

        boolean written = jsonWriter.writeUsingCustomWriter(dummy, false, withCustom);

        assertTrue("Custom writer should have been used and return true", written);
        assertEquals("Custom writer should write the expected JSON fragment",
                "{\"custom\":true}", withCustom.toString());

        // ----- Act & Assert: no custom writer for unrelated type -------------
        StringWriter withoutCustom = new StringWriter();
        String plainString = "just a string";

        boolean notWritten = jsonWriter.writeUsingCustomWriter(plainString, false, withoutCustom);

        assertFalse("No custom writer exists for String, should return false", notWritten);
        assertEquals("Output should remain empty when no custom writer is used",
                "", withoutCustom.toString());

        // ----- Cleanup --------------------------------------------------------
        // Remove the custom writer to avoid side‑effects on other tests.
        // JsonWriter provides a remove method; if it does not exist, this line can be omitted.
        try {
            JsonWriter.removeCustomWriter(Dummy.class);
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // ignore – cleanup is best‑effort
        }
    }
}
