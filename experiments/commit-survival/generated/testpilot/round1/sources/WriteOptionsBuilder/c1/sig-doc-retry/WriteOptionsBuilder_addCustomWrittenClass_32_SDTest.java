package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Test that {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}
 * correctly registers a custom writer and that the writer is invoked during serialization.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_32_SDTest {

    /** Simple POJO used for the custom‑writer test. */
    public static class MyClass {
        public String value = "original";
    }

    /** Custom writer that ignores the actual object and writes a constant JSON string. */
    private static final JsonWriter.JsonClassWriter MY_CLASS_WRITER = new JsonWriter.JsonClassWriter() {
        @Override
        public void write(Object obj, JsonWriter writer, WriteOptions options) throws IOException {
            // Write a JSON string literal "custom-output"
            writer.writeString("custom-output");
        }
    };

    @Test
    public void testAddCustomWrittenClass() {
        // Build WriteOptions with the custom writer registered for MyClass
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomWrittenClass(MyClass.class, MY_CLASS_WRITER);
        WriteOptions options = builder.build();

        // Serialize an instance of MyClass – the custom writer should be used
        MyClass instance = new MyClass();
        String json = JsonWriter.objectToJson(instance, options);

        // The JSON produced by the custom writer is the quoted string "custom-output"
        assertEquals("\"custom-output\"", json);
    }
}
