package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClass_36_SDTest {

    /** Simple POJO used for the test */
    public static class MyClass {
        public int value = 42;
    }

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a custom JsonClassWriter that writes a known JSON string
        // --------------------------------------------------------------------
        JsonClassWriter customWriter = new JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) throws IOException {
                // The writer is invoked instead of the default reflection‑based writer.
                jsonWriter.write("{\"custom\":\"ok\"}");
            }
        };

        // --------------------------------------------------------------------
        // Act – add the custom writer to a new builder and serialize an instance
        // --------------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Verify that the method returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(MyClass.class, customWriter);
        assertSame("addCustomWrittenClass should return the same builder for chaining", builder, returned);

        WriteOptions options = builder.build();

        String json = JsonWriter.objectToJson(new MyClass(), options);

        // --------------------------------------------------------------------
        // Assert – the output must be exactly what the custom writer emitted
        // --------------------------------------------------------------------
        assertEquals("{\"custom\":\"ok\"}", json);
    }
}
