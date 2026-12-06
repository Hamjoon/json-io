package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriter.CustomWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SDTest {

    /** Simple POJO used for the custom‑writer test. */
    private static class Dummy { }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Register a custom writer for Dummy that writes a known JSON token.
        // -----------------------------------------------------------------
        final String expectedJson = "\"custom‑dummy\"";
        CustomWriter dummyWriter = (obj, showType, out) -> out.write(expectedJson);
        JsonWriter.addCustomWriter(Dummy.class, dummyWriter);

        JsonWriter jsonWriter = new JsonWriter();

        // -----------------------------------------------------------------
        // 2️⃣  Verify that the custom writer is invoked and the method returns true.
        // -----------------------------------------------------------------
        StringWriter sw1 = new StringWriter();
        boolean written1 = jsonWriter.writeUsingCustomWriter(new Dummy(), false, sw1);
        assertTrue("Custom writer should have been used", written1);
        assertEquals("Output should match the custom writer's JSON", expectedJson, sw1.toString());

        // -----------------------------------------------------------------
        // 3️⃣  Verify that a class without a custom writer returns false and writes nothing.
        // -----------------------------------------------------------------
        StringWriter sw2 = new StringWriter();
        boolean written2 = jsonWriter.writeUsingCustomWriter(new Object(), false, sw2);
        assertFalse("No custom writer exists for Object, should return false", written2);
        assertEquals("No output should be written when no custom writer is present", "", sw2.toString());

        // -----------------------------------------------------------------
        // 4️⃣  Clean‑up: remove the custom writer so it does not affect other tests.
        // -----------------------------------------------------------------
        JsonWriter.removeCustomWriter(Dummy.class);
    }
}
