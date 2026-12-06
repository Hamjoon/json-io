package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriter.CustomWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SBDTest {

    // simple POJOs for the test
    private static class MyClass { }
    private static class NoCustom { }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up a JsonWriter and register a custom writer for MyClass
        // -----------------------------------------------------------------
        JsonWriter jsonWriter = new JsonWriter();

        jsonWriter.addCustomWriter(MyClass.class, new CustomWriter() {
            @Override
            public void write(Object o, boolean showType, Writer output) throws IOException {
                // custom JSON representation – deliberately simple
                output.write("{\"custom\":true}");
            }
        });

        // -----------------------------------------------------------------
        // 2. Verify that an instance of MyClass is written using the custom writer
        // -----------------------------------------------------------------
        MyClass myInstance = new MyClass();
        StringWriter customOut = new StringWriter();

        boolean customResult = jsonWriter.writeUsingCustomWriter(myInstance, true, customOut);

        assertTrue("Custom writer should have been invoked and returned true", customResult);
        assertEquals("Custom writer should produce the expected JSON", "{\"custom\":true}", customOut.toString());

        // -----------------------------------------------------------------
        // 3. Verify that an object without a custom writer returns false
        // -----------------------------------------------------------------
        NoCustom noCustomInstance = new NoCustom();
        StringWriter defaultOut = new StringWriter();

        boolean defaultResult = jsonWriter.writeUsingCustomWriter(noCustomInstance, false, defaultOut);

        assertFalse("No custom writer registered – method should return false", defaultResult);
        assertEquals("Writer should remain untouched when no custom writer is present", "", defaultOut.toString());
    }
}
