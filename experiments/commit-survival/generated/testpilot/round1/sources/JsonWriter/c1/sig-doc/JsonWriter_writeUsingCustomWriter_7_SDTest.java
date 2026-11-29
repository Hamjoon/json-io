package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SDTest {

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Simple POJO that will have a custom writer registered for it.
        class MyClass {}

        // Custom writer that writes a deterministic JSON fragment.
        JsonWriter.CustomWriter customWriter = (obj, showType, out) -> out.write("{\"custom\":true}");

        // Register the custom writer for MyClass.
        JsonWriter.addCustomWriter(MyClass.class, customWriter);

        JsonWriter jsonWriter = new JsonWriter();
        MyClass myInstance = new MyClass();

        // ----- Act -----------------------------------------------------------
        StringWriter outputWithWriter = new StringWriter();
        boolean written = jsonWriter.writeUsingCustomWriter(myInstance, false, outputWithWriter);

        // ----- Assert --------------------------------------------------------
        assertTrue("Custom writer should have been used and method should return true", written);
        assertEquals("Custom writer should produce the expected JSON", "{\"custom\":true}", outputWithWriter.toString());

        // Verify that a class without a custom writer returns false and writes nothing.
        StringWriter outputWithoutWriter = new StringWriter();
        boolean notWritten = jsonWriter.writeUsingCustomWriter(new Object(), false, outputWithoutWriter);
        assertFalse("No custom writer registered for Object, should return false", notWritten);
        assertEquals("No output should be written when no custom writer is present", "", outputWithoutWriter.toString());

        // ----- Cleanup --------------------------------------------------------
        // Remove the custom writer to avoid side‑effects on other tests (if supported).
        try {
            JsonWriter.removeCustomWriter(MyClass.class);
        } catch (Throwable ignored) {
            // If the library does not provide a removal API, we simply ignore it.
        }
    }
}
