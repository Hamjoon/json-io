package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_STest {

    /**
     * Helper subclass that makes the protected {@code writeCustom} method visible for testing.
     */
    private static class TestableJsonWriter extends JsonWriter {
        public TestableJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; provide a dummy OutputStream.
            super(new ByteArrayOutputStream());
        }

        @Override
        public boolean writeCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            // delegate to the original protected implementation
            return super.writeCustom(clazz, o, showType, output);
        }
    }

    /**
     * Simple {@link JsonValue} implementation that writes a known JSON fragment.
     */
    private static class MyJsonValue extends JsonValue {
        @Override
        public void toJson(JsonWriter writer) throws IOException {
            // Write a simple JSON string literal
            writer.write("\"custom\"");
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        TestableJsonWriter writer = new TestableJsonWriter();

        // -----------------------------------------------------------------
        // 1. Object that implements JsonValue – should be handled specially
        // -----------------------------------------------------------------
        MyJsonValue custom = new MyJsonValue();
        StringWriter out1 = new StringWriter();

        boolean resultCustom = writer.writeCustom(MyJsonValue.class, custom, false, out1);
        assertTrue("writeCustom should return true for JsonValue implementations", resultCustom);
        assertEquals("Custom JSON output should match the value written by MyJsonValue",
                "\"custom\"", out1.toString());

        // -----------------------------------------------------------------
        // 2. Plain object – should not be treated as custom and return false
        // -----------------------------------------------------------------
        Object plain = new Object();
        StringWriter out2 = new StringWriter();

        boolean resultPlain = writer.writeCustom(Object.class, plain, false, out2);
        assertFalse("writeCustom should return false for non‑JsonValue objects", resultPlain);
        assertEquals("No output should be written for non‑custom objects", "", out2.toString());
    }
}
