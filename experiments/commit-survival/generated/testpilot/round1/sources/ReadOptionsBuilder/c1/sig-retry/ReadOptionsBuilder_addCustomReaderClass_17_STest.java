package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_17_STest {

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange: create a builder and a mock custom reader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Class<?> targetClass = String.class; // any class is fine for the test

        // Act: add the custom reader
        ReadOptionsBuilder returned = builder.addCustomReaderClass(targetClass, mockReader);

        // Assert: the builder returns itself (fluent API)
        assertSame("addCustomReaderClass should return the same builder instance", builder, returned);

        // Build the ReadOptions instance – the map of custom readers lives inside ReadOptions,
        // not directly inside the builder.
        ReadOptions options = builder.build();

        // Use reflection to access the private map that stores custom readers inside ReadOptions
        Field mapField = ReadOptions.class.getDeclaredField("customReaderClassMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(options);

        // Verify that the map contains the expected entry
        assertNotNull("Custom reader map should not be null", customMap);
        assertTrue("Custom reader map should contain the target class as a key", customMap.containsKey(targetClass));
        assertSame("Custom reader map should contain the exact mock reader instance",
                mockReader, customMap.get(targetClass));
    }
}
