package com.cedarsoftware.io;

import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SBDTest {

    /** Simple POJO used for the custom‑writer test. */
    private static class MyClass {
        // no fields needed
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // --------------------------------------------------------------------
        // 1. Register a custom writer for MyClass.
        // --------------------------------------------------------------------
        JsonWriter.CustomWriter myCustomWriter = (obj, showType, output) ->
                output.write("{\"custom\":\"value\"}");

        // Register the custom writer using the static API.
        JsonWriter.addCustomWriter(MyClass.class, myCustomWriter);

        // --------------------------------------------------------------------
        // 2. Verify that writeUsingCustomWriter returns true and writes the
        //    expected JSON when the object has a registered custom writer.
        // --------------------------------------------------------------------
        Writer outWithCustom = new StringWriter();
        boolean writtenWithCustom = JsonWriter.writeUsingCustomWriter(new MyClass(), true, outWithCustom);

        assertTrue("Expected writeUsingCustomWriter to return true for a class with a custom writer",
                writtenWithCustom);
        assertEquals("Custom writer should produce the exact JSON fragment",
                "{\"custom\":\"value\"}", outWithCustom.toString());

        // --------------------------------------------------------------------
        // 3. Verify that writeUsingCustomWriter returns false and writes nothing
        //    when the object does NOT have a custom writer.
        // --------------------------------------------------------------------
        Writer outWithoutCustom = new StringWriter();
        boolean writtenWithoutCustom = JsonWriter.writeUsingCustomWriter(new Object(), true, outWithoutCustom);

        assertFalse("Expected writeUsingCustomWriter to return false for a class without a custom writer",
                writtenWithoutCustom);
        assertEquals("No output should be written when there is no custom writer", "", outWithoutCustom.toString());

        // --------------------------------------------------------------------
        // 4. Clean‑up: remove the custom writer to avoid side‑effects for other tests.
        // --------------------------------------------------------------------
        JsonWriter.removeCustomWriter(MyClass.class);
    }
}
