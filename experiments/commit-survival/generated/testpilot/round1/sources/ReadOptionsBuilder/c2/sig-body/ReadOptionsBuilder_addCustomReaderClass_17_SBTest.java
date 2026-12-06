package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_17_SBTest {

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange: create a builder and a mock custom reader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader<String> mockReader = (JsonReader.JsonClassReader<String>) Mockito.mock(JsonReader.JsonClassReader.class);

        // Act: add the custom reader for String.class
        ReadOptionsBuilder returned = builder.addCustomReaderClass(String.class, mockReader);

        // Assert: the builder returns itself (fluent API)
        assertSame("addCustomReaderClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a private Map called 'customReaderClasses'
        Field mapField = options.getClass().getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader<?>> customReaderMap = (Map<Class<?>, JsonReader.JsonClassReader<?>>) mapField.get(options);

        // Verify that the map contains the entry we added
        assertNotNull("customReaderClasses map should not be null", customReaderMap);
        assertTrue("customReaderClasses map should contain the key String.class", customReaderMap.containsKey(String.class));
        assertSame("The stored custom reader should be the same instance that was added",
                mockReader, customReaderMap.get(String.class));
    }
}
