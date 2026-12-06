package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SDTest {

    // Simple POJO used for the custom‑writer test
    public static class MyClass { }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // --------------------------------------------------------------------
        // 1️⃣  Register a custom writer for MyClass that writes a known JSON token
        // --------------------------------------------------------------------
        JsonWriter.CustomWriter myCustomWriter = (obj, jsonWriter, output) -> {
            // The custom writer is responsible for writing directly to the supplied Writer
            output.write("\"myCustom\"");
        };
        // Register the writer (the library keeps a static map of custom writers)
        JsonWriter.addCustomWriter(MyClass.class, myCustomWriter);

        // --------------------------------------------------------------------
        // 2️⃣  Verify that writeUsingCustomWriter returns true and writes the token
        // --------------------------------------------------------------------
        Writer writer1 = new StringWriter();
        boolean written1 = JsonWriter.writeUsingCustomWriter(new MyClass(), false, writer1);
        assertTrue("Custom writer should have been used", written1);
        assertEquals("Custom writer should have written the expected JSON", "\"myCustom\"", writer1.toString());

        // --------------------------------------------------------------------
        // 3️⃣  Verify the behaviour when no custom writer is registered
        // --------------------------------------------------------------------
        Writer writer2 = new StringWriter();
        boolean written2 = JsonWriter.writeUsingCustomWriter("plain string", false, writer2);
        assertFalse("No custom writer exists for String, should return false", written2);
        assertEquals("Writer should remain empty when no custom writer is used", "", writer2.toString());

        // --------------------------------------------------------------------
        // 4️⃣  Clean‑up: remove the custom writer so other tests are not affected
        // --------------------------------------------------------------------
        JsonWriter.addCustomWriter(MyClass.class, null);
    }
}
