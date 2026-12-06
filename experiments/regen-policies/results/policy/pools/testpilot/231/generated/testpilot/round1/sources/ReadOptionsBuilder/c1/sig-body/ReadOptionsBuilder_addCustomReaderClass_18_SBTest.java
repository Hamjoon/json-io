package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SBTest {

    // Simple dummy class used as a key for the custom reader map
    private static class DummyClass {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange: create a builder and a mock JsonClassReader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader<DummyClass> mockReader =
                (JsonReader.JsonClassReader<DummyClass>) Mockito.mock(JsonReader.JsonClassReader.class);

        // Act: add the custom reader for DummyClass
        builder.addCustomReaderClass(DummyClass.class, mockReader);

        // Use reflection to obtain the internal options object
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to obtain the customReaderClasses map from the options object
        Field mapField = options.getClass().getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader<?>> customReaderMap =
                (Map<Class<?>, JsonReader.JsonClassReader<?>>) mapField.get(options);

        // Assert: the map contains the entry we added
        assertNotNull("customReaderClasses map should not be null", customReaderMap);
        assertTrue("Map should contain DummyClass as a key", customReaderMap.containsKey(DummyClass.class));
        assertSame("The stored reader should be the same instance that was added",
                mockReader, customReaderMap.get(DummyClass.class));
    }
}
