package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.util.Map;

/**
 * Tests the {@code JsonWriter#writeArrayElementIfMatching(Class<?>, Object, boolean, Writer)} method.
 */
public class JsonWriter_writeArrayElementIfMatching_8_SDTest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // -----------------------------------------------------------------
        // 1) Create a JsonWriter instance (the constructor expects an OutputStream)
        // -----------------------------------------------------------------
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());

        // -----------------------------------------------------------------
        // 2) Register a custom writer for a dummy class using the public API.
        // -----------------------------------------------------------------
        class Dummy {}

        // The JsonWriter provides a public method to add custom writers.
        writer.addCustomWriter(Dummy.class, (obj, out) -> out.write("\"custom\""));

        // -----------------------------------------------------------------
        // 3) When the element's class matches a registered custom writer,
        //    the method should write the element and return true.
        // -----------------------------------------------------------------
        StringWriter output = new StringWriter();
        boolean written = writer.writeArrayElementIfMatching(Dummy.class, new Dummy(), false, output);
        assertTrue("Expected the custom writer to be invoked", written);
        assertThat("Output should contain the custom JSON fragment",
                output.toString(), Matchers.containsString("\"custom\""));

        // -----------------------------------------------------------------
        // 4) When there is no custom writer for the element's class,
        //    the method should return false and leave the output untouched.
        // -----------------------------------------------------------------
        output.getBuffer().setLength(0); // clear the buffer

        boolean notWritten = writer.writeArrayElementIfMatching(String.class, "plain text", false, output);
        assertFalse("Expected no custom writer to be found", notWritten);
        assertEquals("Output should remain empty when no writer matches", "", output.toString());
    }
}
