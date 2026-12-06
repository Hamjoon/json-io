package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomWrittenClasses_35_SBTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a mock JsonClassWriter and a map containing one entry
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act – add the custom map to a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomWrittenClasses(customMap);

        // Use reflection to obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Use reflection again to obtain the private customWrittenClasses map
        Field customWrittenClassesField = writeOptions.getClass()
                .getDeclaredField("customWrittenClasses");
        customWrittenClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customWrittenClassesField.get(writeOptions);

        // Assert – the internal map contains the entry we added
        assertNotNull("Internal customWrittenClasses map should not be null", internalMap);
        // The builder may pre‑populate the map with many default entries, so we only verify that
        // our entry is present and correctly associated.
        assertTrue("Map should contain the String.class key", internalMap.containsKey(String.class));
        assertSame("Map should contain the same writer instance we supplied",
                mockWriter, internalMap.get(String.class));
    }
}
