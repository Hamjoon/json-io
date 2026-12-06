package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;

/**
 * Tests the {@code JsonWriter#writeUsingCustomWriter(Object, boolean, Writer)} method.
 */
public class JsonWriter_writeUsingCustomWriter_7_SBDTest {

    /** Simple class for which we will register a custom writer. */
    static class MyClass {}

    /** Simple class for which no custom writer will be registered. */
    static class NoCustomClass {}

    @Test
    public void testWriteUsingCustomWriter() throws IOException {
        // Create a JsonWriter instance.
        JsonWriter jsonWriter = new JsonWriter();

        // Register a custom writer for MyClass that writes a known JSON fragment.
        jsonWriter.addCustomWriter(MyClass.class, new JsonWriter.CustomWriter() {
            @Override
            public void write(Object o, boolean showType, Writer out) throws IOException {
                out.write("{\"custom\":true}");
            }
        });

        // -----------------------------------------------------------------
        // 1. Verify that the custom writer is invoked and the method returns true.
        // -----------------------------------------------------------------
        MyClass myObj = new MyClass();
        StringWriter sw = new StringWriter();
        boolean written = jsonWriter.writeUsingCustomWriter(myObj, true, sw);

        assertTrue("Custom writer should have been used and return true", written);
        assertEquals("The output should be exactly what the custom writer wrote",
                     "{\"custom\":true}", sw.toString());

        // -----------------------------------------------------------------
        // 2. Verify that for a class without a custom writer the method returns false
        //    and nothing is written to the output.
        // -----------------------------------------------------------------
        NoCustomClass otherObj = new NoCustomClass();
        StringWriter sw2 = new StringWriter();
        boolean notWritten = jsonWriter.writeUsingCustomWriter(otherObj, true, sw2);

        assertFalse("No custom writer exists for this class, should return false", notWritten);
        assertEquals("Output should remain empty when no custom writer is used",
                     "", sw2.toString());
    }
}
