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
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // Act: add the custom reader for String.class
        ReadOptionsBuilder returned = builder.addCustomReaderClass(String.class, mockReader);

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("addCustomReaderClass should return the same builder instance", builder, returned);

        // Assert 2: the internal map now contains the entry we added.
        // The map is private; use reflection to obtain it.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(builder);

        assertNotNull("Custom reader map should not be null after adding a reader", customMap);
        assertTrue("Custom reader map should contain the key String.class", customMap.containsKey(String.class));
        assertSame("The stored custom reader should be the mock we supplied", mockReader, customMap.get(String.class));
    }
}
