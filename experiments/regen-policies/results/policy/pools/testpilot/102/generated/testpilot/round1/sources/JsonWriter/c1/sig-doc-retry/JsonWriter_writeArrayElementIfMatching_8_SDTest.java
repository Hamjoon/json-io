package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_SDTest {

    // Simple POJO used for the test
    public static class Dummy { }

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Register a custom writer for Dummy class
        // -----------------------------------------------------------------
        JsonWriter.addCustomWriter(Dummy.class,
                (obj, out) -> out.write("\"custom-dummy\""));

        // -----------------------------------------------------------------
        // 2. Verify that the method writes the custom value and returns true
        // -----------------------------------------------------------------
        Writer writerWithCustom = new StringWriter();
        Dummy dummyInstance = new Dummy();

        // JsonWriter does not have a no‑arg constructor; use the OutputStream ctor.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        boolean resultWithCustom = jsonWriter.writeArrayElementIfMatching(
                Dummy.class,               // array component class
                dummyInstance,             // object to write
                false,                     // showType flag (irrelevant for custom writer)
                writerWithCustom);         // output writer

        assertTrue("Expected writeArrayElementIfMatching to return true when a custom writer is registered",
                resultWithCustom);
        assertEquals("Custom writer output not as expected",
                "\"custom-dummy\"", writerWithCustom.toString());

        // -----------------------------------------------------------------
        // 3. Verify that for a class without a custom writer the method returns false
        //    and does not modify the output writer.
        // -----------------------------------------------------------------
        Writer writerWithoutCustom = new StringWriter();
        String before = writerWithoutCustom.toString();

        boolean resultWithoutCustom = jsonWriter.writeArrayElementIfMatching(
                String.class,              // a class that has no custom writer registered
                "plain string",            // object to write
                false,
                writerWithoutCustom);

        assertFalse("Expected writeArrayElementIfMatching to return false when no custom writer is registered",
                resultWithoutCustom);
        assertEquals("Writer should not be modified when no custom writer matches",
                before, writerWithoutCustom.toString());

        // -----------------------------------------------------------------
        // 4. Clean up: remove the custom writer to avoid side‑effects for other tests
        // -----------------------------------------------------------------
        // JsonWriter does not expose a removeCustomWriter(Class) method in this version,
        // but adding a null writer effectively clears the registration.
        JsonWriter.addCustomWriter(Dummy.class, null);
    }
}
