package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_STest {

    // Simple POJO that implements JsonValue to provide custom JSON output.
    public static class SimpleCustom implements JsonValue {
        @Override
        public void writeJson(JsonWriter writer) throws IOException {
            // Write a JSON string literal "hello"
            writer.writeString("hello");
        }
    }

    // Subclass JsonWriter to expose the protected writeCustom method for testing.
    private static class TestableJsonWriter extends JsonWriter {
        public TestableJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; use the OutputStream constructor.
            super(new ByteArrayOutputStream());
        }

        public boolean callWriteCustom(Class<?> arrayComponentClass,
                                       Object o,
                                       boolean showType,
                                       StringWriter output) throws IOException {
            // The original method expects a java.io.Writer; StringWriter is a subclass.
            return super.writeCustom(arrayComponentClass, o, showType, output);
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // Arrange
        SimpleCustom customObj = new SimpleCustom();
        TestableJsonWriter writer = new TestableJsonWriter();
        StringWriter out = new StringWriter();

        // Act
        boolean handled = writer.callWriteCustom(SimpleCustom.class, customObj, false, out);
        String json = out.toString();

        // Assert
        assertTrue("writeCustom should report that it handled the object", handled);
        // The custom JsonValue implementation writes the plain string "hello",
        // which should be emitted as a JSON string literal.
        assertEquals("\"hello\"", json);
    }
}
