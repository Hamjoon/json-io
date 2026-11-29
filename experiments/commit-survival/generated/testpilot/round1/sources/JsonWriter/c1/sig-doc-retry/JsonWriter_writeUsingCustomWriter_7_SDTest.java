package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SDTest {

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Simple POJO that will have a custom writer registered for it.
        class MyClass {}

        // Register a custom writer that writes a deterministic JSON fragment.
        // The lambda is inferred to the functional interface expected by addCustomWriter,
        // so we do not need to reference the (non‑existent) JsonWriter.CustomWriter type directly.
        JsonWriter.addCustomWriter(MyClass.class,
                (obj, showType, out) -> out.write("{\"custom\":true}"));

        // JsonWriter does not have a no‑arg constructor; it needs an OutputStream.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        MyClass myInstance = new MyClass();

        // ----- Act -----------------------------------------------------------
        StringWriter outputWithWriter = new StringWriter();
        boolean written = jsonWriter.writeUsingCustomWriter(myInstance, false, outputWithWriter);

        // ----- Assert --------------------------------------------------------
        assertTrue("Custom writer should have been used and method should return true", written);
        assertEquals("Custom writer should produce the expected JSON",
                "{\"custom\":true}", outputWithWriter.toString());

        // Verify that a class without a custom writer returns false and writes nothing.
        StringWriter outputWithoutWriter = new StringWriter();
        boolean notWritten = jsonWriter.writeUsingCustomWriter(new Object(), false, outputWithoutWriter);
        assertFalse("No custom writer registered for Object, should return false", notWritten);
        assertEquals("No output should be written when no custom writer is present", "", outputWithoutWriter.toString());

        // ----- Cleanup --------------------------------------------------------
        // Attempt to remove the custom writer if the library provides such a method.
        // Use reflection so the test compiles even when the method does not exist.
        try {
            JsonWriter.class
                    .getMethod("removeCustomWriter", Class.class)
                    .invoke(null, MyClass.class);
        } catch (Throwable ignored) {
            // If the library does not support removal, we simply ignore it.
        }
    }
}
