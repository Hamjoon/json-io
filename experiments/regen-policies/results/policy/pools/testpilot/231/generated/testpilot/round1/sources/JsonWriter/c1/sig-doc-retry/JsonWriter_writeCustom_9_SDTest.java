package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SDTest {

    /** Simple POJO used for the custom‑writer test. */
    public static class MyClass {
        // no fields needed
    }

    /** Subclass that makes the protected writeCustom method visible for testing. */
    private static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; supply a dummy OutputStream.
            super(new ByteArrayOutputStream());
        }

        boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer w) throws IOException {
            return super.writeCustom(clazz, o, showType, w);
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // --------------------------------------------------------------------
        // 1. Register a custom writer for MyClass that writes a fixed JSON token.
        // --------------------------------------------------------------------
        JsonWriter.addCustomWriter(MyClass.class,
                (obj, output) -> output.write("\"myCustom\""));

        // --------------------------------------------------------------------
        // 2. Verify that writeCustom returns true and writes the custom token.
        // --------------------------------------------------------------------
        TestableJsonWriter writer = new TestableJsonWriter();
        StringWriter out = new StringWriter();

        boolean result = writer.callWriteCustom(MyClass.class, new MyClass(), false, out);
        assertTrue("writeCustom should return true when a custom writer is present", result);
        assertEquals("Custom writer output should be written unchanged",
                "\"myCustom\"", out.toString());

        // --------------------------------------------------------------------
        // 3. Verify that when no custom writer is registered the method returns false
        //    and does not modify the output.
        // --------------------------------------------------------------------
        out.getBuffer().setLength(0); // clear the StringWriter
        boolean noWriterResult = writer.callWriteCustom(String.class, "plain", false, out);
        assertFalse("writeCustom should return false when no custom writer is registered", noWriterResult);
        assertEquals("Output should remain unchanged when no custom writer is used", "", out.toString());

        // --------------------------------------------------------------------
        // 4. Clean‑up: remove the custom writer to avoid side‑effects for other tests.
        // --------------------------------------------------------------------
        JsonWriter.removeCustomWriter(MyClass.class);
    }
}
