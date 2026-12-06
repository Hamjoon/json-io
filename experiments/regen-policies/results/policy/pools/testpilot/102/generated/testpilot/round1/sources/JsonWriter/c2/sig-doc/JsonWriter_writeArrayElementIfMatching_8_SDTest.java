package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code JsonWriter#writeArrayElementIfMatching(Class<?>, Object, boolean, Writer)} method.
 */
public class JsonWriter_writeArrayElementIfMatching_8_SDTest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // Prepare a JsonWriter that writes to a StringWriter
        StringWriter output = new StringWriter();
        JsonWriter writer = new JsonWriter(output);

        // -----------------------------------------------------------------
        // 1) Register a custom writer for a dummy class using reflection.
        // -----------------------------------------------------------------
        class Dummy {}

        // The JsonWriter keeps its custom writers in a private map called
        // "customWriters".  We make it accessible and add a writer that simply
        // writes the literal string "\"custom\"".
        Field customWritersField = JsonWriter.class.getDeclaredField("customWriters");
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.CustomWriter> customWriters =
                (Map<Class<?>, JsonWriter.CustomWriter>) customWritersField.get(writer);

        customWriters.put(Dummy.class, (obj, out) -> out.write("\"custom\""));

        // --------------------------------------------------------------
        // 2) When the element's class matches a registered custom writer,
        //    the method should write the element and return true.
        // --------------------------------------------------------------
        boolean written = writer.writeArrayElementIfMatching(Dummy.class, new Dummy(), false, output);
        assertTrue("Expected the custom writer to be invoked", written);
        assertThat("Output should contain the custom JSON fragment",
                output.toString(), Matchers.containsString("\"custom\""));

        // --------------------------------------------------------------
        // 3) When there is no custom writer for the element's class,
        //    the method should return false and leave the output untouched.
        // --------------------------------------------------------------
        // Clear the buffer for a clean second test
        output.getBuffer().setLength(0);

        boolean notWritten = writer.writeArrayElementIfMatching(String.class, "plain text", false, output);
        assertFalse("Expected no custom writer to be found", notWritten);
        assertEquals("Output should remain empty when no writer matches", "", output.toString());
    }
}
