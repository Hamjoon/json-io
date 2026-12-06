package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addCustomReaderClass(Class, JsonReader.JsonClassReader)}.
 */
public class ReadOptionsBuilder_addCustomReaderClass_18_STest {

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

        // Use reflection to obtain the private map that stores custom readers
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customMap = (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(builder);

        // Verify that the map contains exactly one entry and that it matches what we added
        assertNotNull("Custom reader map should not be null", customMap);
        assertEquals("Custom reader map should contain exactly one entry", 1, customMap.size());
        assertTrue("Custom reader map should contain the String class as key", customMap.containsKey(String.class));
        assertSame("The stored custom reader should be the mock we supplied", mockReader, customMap.get(String.class));
    }
}
