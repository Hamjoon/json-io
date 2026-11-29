package com.cedarsoftware.io;

import com.cedarsoftware.util.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.WriteOptions;
import com.cedarsoftware.util.io.JsonWriter;
import com.cedarsoftware.util.io.JsonWriter.JsonClassWriter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClass_32_SBDTest {

    // Simple POJO used for the test
    public static class MyClass {
        public String value = "original";
    }

    @Test
    public void testAddCustomWrittenClass() {
        // Arrange: create a custom writer that always writes the JSON string "custom"
        JsonClassWriter<MyClass> customWriter = new JsonClassWriter<MyClass>() {
            @Override
            public void write(JsonWriter writer, MyClass obj) {
                writer.writeString("custom");
            }
        };

        // Build WriteOptions with the custom writer registered for MyClass
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomWrittenClass(MyClass.class, customWriter);
        WriteOptions options = builder.build();

        // Act: serialize an instance of MyClass using the options that contain the custom writer
        String json = JsonWriter.objectToJson(new MyClass(), options);

        // Assert: the output should be the JSON string produced by the custom writer
        assertEquals("\"custom\"", json);
    }
}
