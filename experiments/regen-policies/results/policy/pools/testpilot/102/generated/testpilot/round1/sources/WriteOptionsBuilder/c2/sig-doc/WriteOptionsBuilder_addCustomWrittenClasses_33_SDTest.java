package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClasses_33_SDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and a map with a mocked JsonClassWriter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        @SuppressWarnings("unchecked")
        JsonWriter.JsonClassWriter<String> mockWriter =
                (JsonWriter.JsonClassWriter<String>) Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act – add the custom map to the builder
        builder.addCustomWrittenClasses(customMap);

        // Assert – the internal map inside WriteOptionsBuilder now contains the entry
        // The field name in the current json‑io source is "customWriters"
        Field field = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        assertNotNull("Internal custom writers map should not be null", internalMap);
        assertTrue("Internal map should contain the String class key", internalMap.containsKey(String.class));
        assertSame("The writer stored in the internal map should be the mock we supplied",
                mockWriter, internalMap.get(String.class));
    }
}
