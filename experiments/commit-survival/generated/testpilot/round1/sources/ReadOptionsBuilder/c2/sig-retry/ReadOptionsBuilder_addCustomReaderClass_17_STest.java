package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#addCustomReaderClass(Class, JsonReader.JsonClassReader)}.
 */
public class ReadOptionsBuilder_addCustomReaderClass_17_STest {

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // JsonClassReader is not generic in the library, so we use the raw type.
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Class<String> targetClass = String.class;

        // Act
        ReadOptionsBuilder returnedBuilder = builder.addCustomReaderClass(targetClass, mockReader);
        ReadOptions options = builder.build();

        // Assert
        // The builder should return itself for fluent usage
        assertSame("addCustomReaderClass should return the same builder instance", builder, returnedBuilder);

        // The built ReadOptions must contain the custom reader mapping.
        // The map is stored in a private field; we access it via reflection.
        Field mapField = ReadOptions.class.getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaderMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(options);

        assertNotNull("Custom reader map should not be null", customReaderMap);
        assertEquals("Custom reader map should contain exactly one entry", 1, customReaderMap.size());
        assertTrue("Custom reader map should contain the target class as key",
                customReaderMap.containsKey(targetClass));
        assertSame("The stored custom reader should be the mock we supplied",
                mockReader, customReaderMap.get(targetClass));
    }
}
