package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriter.CustomWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeArrayElementIfMatching_8_SDTest {

    /** Simple POJO used only for this test */
    public static class Dummy {
        // no fields needed
    }

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1. Register a custom writer for Dummy that writes a known token.
        // -----------------------------------------------------------------
        CustomWriter dummyWriter = (obj, output) -> output.write("\"dummy\"");
        JsonWriter.addCustomWriter(Dummy.class, dummyWriter);

        // -----------------------------------------------------------------
        // 2. Verify that the method writes the element when a matching writer exists.
        // -----------------------------------------------------------------
        JsonWriter jsonWriter = new JsonWriter();               // default instance
        Writer out1 = new StringWriter();
        boolean written1 = jsonWriter.writeArrayElementIfMatching(
                Dummy.class,               // array component class
                new Dummy(),               // object to write
                false,                     // showType flag (irrelevant for custom writer)
                out1);                     // destination writer

        assertTrue("Custom writer should have been invoked", written1);
        assertEquals("Custom writer output is not as expected", "\"dummy\"", out1.toString());

        // -----------------------------------------------------------------
        // 3. Verify that the method returns false and writes nothing when no
        //    custom writer matches the supplied class.
        // -----------------------------------------------------------------
        Writer out2 = new StringWriter();
        boolean written2 = jsonWriter.writeArrayElementIfMatching(
                String.class,              // a class with no custom writer registered
                "plain string",            // object to write
                false,
                out2);

        assertFalse("No custom writer should be found for String", written2);
        assertEquals("Writer should remain empty when no custom writer matches", "", out2.toString());

        // -----------------------------------------------------------------
        // 4. Clean‑up: remove the custom writer so it does not affect other tests.
        // -----------------------------------------------------------------
        JsonWriter.removeCustomWriter(Dummy.class);
    }
}
