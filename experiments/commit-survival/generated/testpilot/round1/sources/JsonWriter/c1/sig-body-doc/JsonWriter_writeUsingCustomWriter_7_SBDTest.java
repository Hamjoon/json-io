package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SBDTest {

    // Simple POJO used for the custom‑writer test
    private static class MyClass { }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Register a custom writer for MyClass
        // -----------------------------------------------------------------
        JsonWriter.addCustomWriter(MyClass.class, (obj, showType, output) -> {
            // The custom writer simply writes a fixed JSON fragment.
            output.write("{\"custom\":true}");
        });

        // -----------------------------------------------------------------
        // 2️⃣  Verify that the custom writer is invoked and the method
        //     returns true.
        // -----------------------------------------------------------------
        Writer outWithCustom = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter();

        boolean written = jsonWriter.writeUsingCustomWriter(new MyClass(), true, outWithCustom);
        assertTrue("Expected writeUsingCustomWriter to return true when a custom writer is present", written);
        assertEquals("Custom writer should have produced the expected JSON",
                "{\"custom\":true}", outWithCustom.toString());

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
        // 4️⃣  Clean‑up: remove the custom writer so it does not affect other tests.
        // -----------------------------------------------------------------
        JsonWriter.removeCustomWriter(MyClass.class);
    }
}
