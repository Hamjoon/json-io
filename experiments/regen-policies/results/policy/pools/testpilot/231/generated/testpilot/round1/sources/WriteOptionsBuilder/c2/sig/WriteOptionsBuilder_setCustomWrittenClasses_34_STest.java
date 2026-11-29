package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_34_STest {

    @Test
    public void testSetCustomWrittenClasses() {
        // A simple POJO that we will serialize
        class TestClass {
            public int value = 42;
        }

        // Custom writer that will be used for TestClass
        JsonWriter.JsonClassWriter customWriter = (obj, writer, options) -> writer.write("{\"custom\":true}");

        // Build the map expected by setCustomWrittenClasses
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(TestClass.class, customWriter);

        // Create WriteOptions using the builder method under test
        WriteOptions options = new WriteOptionsBuilder()
                .setCustomWrittenClasses(customMap)
                .build();

        // Serialize an instance of TestClass with the custom options
        String json = JsonWriter.objectToJson(new TestClass(), options);

        // The custom writer should have been invoked, producing exactly the JSON we defined
        assertEquals("{\"custom\":true}", json);
    }
}
