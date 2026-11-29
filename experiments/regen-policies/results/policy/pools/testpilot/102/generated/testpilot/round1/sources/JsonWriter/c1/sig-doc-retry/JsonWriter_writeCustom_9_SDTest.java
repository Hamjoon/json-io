package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonWriter;
import com.cedarsoftware.util.io.JsonWriter.CustomWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SDTest {

    /** Simple POJO used for custom‑writer testing. */
    public static class MyClass {
        // no fields needed
    }

    /**
     * Subclass that exposes the protected {@code writeCustom} method for testing.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; use a dummy OutputStream.
            super(new ByteArrayOutputStream());
        }

        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // --------------------------------------------------------------------
        // 1. Register a custom writer for MyClass that writes a known token.
        // --------------------------------------------------------------------
        CustomWriter myWriter = (obj, out) -> out.write("\"myCustom\"");
        JsonWriter.addCustomWriter(MyClass.class, myWriter);

        // --------------------------------------------------------------------
        // 2. Verify that writeCustom returns true and writes the custom token.
        // --------------------------------------------------------------------
        MyClass instance = new MyClass();
        StringWriter sw = new StringWriter();
        TestJsonWriter writer = new TestJsonWriter();

        boolean resultWithCustom = writer.callWriteCustom(MyClass.class, instance, false, sw);
        assertTrue("writeCustom should return true when a custom writer is present", resultWithCustom);
        assertEquals("Custom writer output should be written to the Writer",
                "\"myCustom\"", sw.toString());

        // --------------------------------------------------------------------
        // 3. Verify that writeCustom returns false for a type without a custom writer.
        // --------------------------------------------------------------------
        StringWriter sw2 = new StringWriter();
        boolean resultWithoutCustom = writer.callWriteCustom(String.class, "plain", false, sw2);
        assertFalse("writeCustom should return false when no custom writer is registered", resultWithoutCustom);
        assertEquals("Writer should remain empty when no custom writer is used", "", sw2.toString());

        // --------------------------------------------------------------------
        // 4. Clean‑up: remove the custom writer to avoid side‑effects on other tests.
        // --------------------------------------------------------------------
        JsonWriter.removeCustomWriter(MyClass.class);
    }
}
