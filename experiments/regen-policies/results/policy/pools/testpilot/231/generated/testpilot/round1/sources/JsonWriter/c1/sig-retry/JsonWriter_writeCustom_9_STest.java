package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_STest {

    /**
     * A simple class that extends {@link JsonValue}. The {@code toJson()} method returns a
     * {@link Map} that the {@link JsonWriter} should serialize as a JSON object.
     */
    public static class SimpleJsonValue extends JsonValue {
        private final Map<String, Object> data;

        public SimpleJsonValue() {
            data = new HashMap<>();
            data.put("a", 1);
        }

        @Override
        public Object toJson() {
            return data;
        }
    }

    /**
     * Exposes the protected {@code writeCustom} method of {@link JsonWriter} for testing.
     */
    private static class TestableJsonWriter extends JsonWriter {
        public TestableJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; give it a dummy OutputStream.
            super(new ByteArrayOutputStream());
        }

        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws java.io.IOException {
            // The original method is protected, so we simply delegate to it.
            return super.writeCustom(clazz, o, showType, output);
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // Arrange: create the writer, the custom object and a StringWriter to capture output.
        TestableJsonWriter writer = new TestableJsonWriter();
        SimpleJsonValue customObj = new SimpleJsonValue();
        Writer out = new StringWriter();

        // Act: invoke the protected writeCustom method.
        boolean result = writer.callWriteCustom(SimpleJsonValue.class, customObj, false, out);

        // Assert: the method should have written the JSON representation of the map returned by toJson().
        assertTrue("writeCustom should return true when it handles the object", result);
        assertEquals("{\"a\":1}", out.toString());
    }
}
