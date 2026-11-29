package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriter.CustomWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SBTest {

    // Simple POJO used for the custom‑writer test
    public static class MyClass {
        public int value = 42;
    }

    @Test
    public void testWriteUsingCustomWriter() throws IOException {
        // -----------------------------------------------------------------
        // Arrange – register a custom writer for MyClass that writes a known
        // JSON fragment and returns true.
        // -----------------------------------------------------------------
        CustomWriter myCustomWriter = (obj, showType, output) -> {
            // The writer must write something deterministic so we can assert on it.
            output.write("{\"custom\":true}");
            // The boolean return value is ignored by JsonWriter.writeUsingCustomWriter;
            // the method returns the result of writeCustom which is true for us.
            return true;
        };
        JsonWriter.addCustomWriter(MyClass.class, myCustomWriter);

        JsonWriter jsonWriter = new JsonWriter();               // default options
        MyClass instance = new MyClass();
        Writer out = new StringWriter();

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        boolean result = jsonWriter.writeUsingCustomWriter(instance, true, out);

        // -----------------------------------------------------------------
        // Assert – the method should have reported success and written the
        // exact JSON fragment we emitted from the custom writer.
        // -----------------------------------------------------------------
        assertTrue("writeUsingCustomWriter should return true for a class with a custom writer", result);
        assertEquals("{\"custom\":true}", out.toString());

        // -----------------------------------------------------------------
        // Additional check – a class without a custom writer must return false
        // and must not modify the output.
        // -----------------------------------------------------------------
        Writer out2 = new StringWriter();
        boolean result2 = jsonWriter.writeUsingCustomWriter(new Object(), false, out2);
        assertFalse("writeUsingCustomWriter should return false for a class without a custom writer", result2);
        assertEquals("", out2.toString());

        // -----------------------------------------------------------------
        // Clean‑up – remove the custom writer so other tests are not affected.
        // -----------------------------------------------------------------
        JsonWriter.removeCustomWriter(MyClass.class);
    }
}
