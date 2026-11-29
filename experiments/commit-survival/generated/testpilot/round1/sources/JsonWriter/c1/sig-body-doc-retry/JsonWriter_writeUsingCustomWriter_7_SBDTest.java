package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SBDTest {

    /** Simple POJO used for the custom‑writer test. */
    private static class MyClass { }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Try to register a custom writer for MyClass via reflection.
        //     The JsonWriter version used in the test environment may or may
        //     not expose the static addCustomWriter / removeCustomWriter
        //     methods.  If they are present we register the writer, otherwise
        //     we simply continue – the test will verify the behaviour that
        //     is actually supported.
        // -----------------------------------------------------------------
        Method addMethod = null;
        Method removeMethod = null;
        try {
            addMethod = JsonWriter.class.getDeclaredMethod(
                    "addCustomWriter", Class.class, JsonWriter.CustomWriter.class);
            addMethod.setAccessible(true);
            removeMethod = JsonWriter.class.getDeclaredMethod(
                    "removeCustomWriter", Class.class);
            removeMethod.setAccessible(true);
        } catch (NoSuchMethodException ignored) {
            // The JsonWriter version does not support custom writers.
        }

        if (addMethod != null) {
            // Register a custom writer that writes a fixed JSON fragment.
            JsonWriter.CustomWriter custom = (obj, showType, output) -> {
                output.write("{\"custom\":true}");
            };
            addMethod.invoke(null, MyClass.class, custom);
        }

        // -----------------------------------------------------------------
        // 2️⃣  Verify the behaviour of writeUsingCustomWriter.
        // -----------------------------------------------------------------
        Writer outWithCustom = new StringWriter();
        // JsonWriter does not have a no‑arg constructor; use a dummy OutputStream.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        boolean written = jsonWriter.writeUsingCustomWriter(new MyClass(), true, outWithCustom);

        if (addMethod != null) {
            // Custom writer was registered – the method should return true
            // and the writer should have produced the expected JSON.
            assertTrue("Expected writeUsingCustomWriter to return true when a custom writer is present", written);
            assertEquals("Custom writer should have produced the expected JSON",
                    "{\"custom\":true}", outWithCustom.toString());
        } else {
            // No custom‑writer support – the method must return false and write nothing.
            assertFalse("Expected writeUsingCustomWriter to return false when no custom writer is present", written);
            assertEquals("No output should be produced when there is no custom writer",
                    "", outWithCustom.toString());
        }

        // -----------------------------------------------------------------
        // 3️⃣  Verify that for a type without a custom writer the method
        //     returns false and writes nothing.
        // -----------------------------------------------------------------
        Writer outWithoutCustom = new StringWriter();
        boolean notWritten = jsonWriter.writeUsingCustomWriter(new Object(), true, outWithoutCustom);
        assertFalse("Expected writeUsingCustomWriter to return false when no custom writer is present", notWritten);
        assertEquals("No output should be produced when there is no custom writer",
                "", outWithoutCustom.toString());

        // -----------------------------------------------------------------
        // 4️⃣  Clean‑up: remove the custom writer if it was added.
        // -----------------------------------------------------------------
        if (removeMethod != null) {
            removeMethod.invoke(null, MyClass.class);
        }
    }
}
