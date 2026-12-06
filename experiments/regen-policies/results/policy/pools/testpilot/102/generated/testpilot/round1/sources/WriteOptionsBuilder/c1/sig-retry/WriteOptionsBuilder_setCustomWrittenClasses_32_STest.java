package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_32_STest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and a custom writer map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        JsonWriter.JsonClassWriter stringWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter jsonWriter, WriteOptions options) {
                jsonWriter.writeString("custom");
            }
        };
        customMap.put(String.class, stringWriter);

        // Act – set the custom map and build the WriteOptions instance
        builder.setCustomWrittenClasses(customMap);
        WriteOptions options = builder.build();

        // Assert – the built WriteOptions must contain the exact map we supplied
        java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("customWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> storedMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(options);

        assertSame("The stored customWrittenClasses map should be the same instance supplied to the builder",
                customMap, storedMap);
        assertEquals("The stored map should contain exactly one entry", 1, storedMap.size());
        assertTrue("The stored map should contain the String class key", storedMap.containsKey(String.class));
        assertSame("The writer associated with String.class should be the same instance",
                stringWriter, storedMap.get(String.class));
    }
}
