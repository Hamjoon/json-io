package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClasses_35_STest {

    @Test
    public void testAddCustomWrittenClasses() {
        // Prepare a custom writer for a specific class
        JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer) {
                writer.writeString("custom");
            }
        };

        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(Integer.class, customWriter);

        // Create a builder and add the custom map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedBuilder = builder.addCustomWrittenClasses(customMap);

        // Verify fluent API – the same builder instance is returned
        assertSame("addCustomWrittenClasses should return the same builder instance", builder, returnedBuilder);

        // Build the WriteOptions and verify the custom writer is present
        WriteOptions options = builder.build();
        assertNotNull("WriteOptions should contain a custom writers map", options.getCustomWriters());
        assertTrue("Custom map should contain the Integer class entry",
                options.getCustomWriters().containsKey(Integer.class));
        assertSame("The stored writer should be the same instance that was added",
                customWriter, options.getCustomWriters().get(Integer.class));
    }
}
