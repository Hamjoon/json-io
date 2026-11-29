package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SDTest {

    // Simple POJO used for the custom‑writer test
    private static class MyClass {
        // no fields needed
    }

    // Another POJO that has no custom writer registered
    private static class OtherClass {
        // no fields needed
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Register a custom writer for MyClass and verify it is used.
        // -----------------------------------------------------------------
        JsonWriter jsonWriter = new JsonWriter();

        JsonWriter.CustomWriter customWriter = (obj, showType, output) -> {
            // The custom writer simply writes a fixed JSON fragment.
            output.write("{\"custom\":true}");
        };

        jsonWriter.addCustomWriter(MyClass.class, customWriter);

        MyClass myInstance = new MyClass();
        StringWriter out1 = new StringWriter();

        boolean written1 = jsonWriter.writeUsingCustomWriter(myInstance, false, out1);

        assertTrue("Custom writer should have been invoked", written1);
        assertEquals("Custom writer output mismatch",
                "{\"custom\":true}", out1.toString());

        // -----------------------------------------------------------------
        // 2. Call the method with a type that has no custom writer.
        //    It should return false and leave the writer untouched.
        // -----------------------------------------------------------------
        StringWriter out2 = new StringWriter();

        boolean written2 = jsonWriter.writeUsingCustomWriter(new OtherClass(), false, out2);

        assertFalse("No custom writer should be found for OtherClass", written2);
        assertEquals("Output should be empty when no custom writer is used",
                "", out2.toString());
    }
}
