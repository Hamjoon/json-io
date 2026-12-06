package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SBDTest {

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange: create a builder and a mock custom reader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> targetClass = String.class; // any class to associate with the custom reader
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // Act: add the custom reader and build the options
        builder.addCustomReaderClass(targetClass, mockReader);
        ReadOptions options = builder.build(); // assumes a build() method returning ReadOptions

        // Assert: the internal map of custom readers contains the entry we added
        // The map is private; use reflection to access it.
        Field mapField = options.getClass().getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaderMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(options);

        assertNotNull("Custom reader map should not be null", customReaderMap);
        assertTrue("Custom reader map should contain the target class",
                customReaderMap.containsKey(targetClass));
        assertSame("Custom reader instance should be the one we added",
                mockReader, customReaderMap.get(targetClass));
    }
}
