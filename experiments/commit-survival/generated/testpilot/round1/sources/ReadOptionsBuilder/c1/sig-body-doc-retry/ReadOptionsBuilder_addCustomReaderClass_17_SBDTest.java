package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_17_SBDTest {

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> targetClass = String.class; // any class to associate a custom reader with
        JsonReader.JsonClassReader customReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // Act
        ReadOptionsBuilder returnedBuilder = builder.addCustomReaderClass(targetClass, customReader);
        ReadOptions options = builder.build();

        // Assert that the builder returns itself for chaining
        assertSame("addCustomReaderClass should return the same builder instance", builder, returnedBuilder);

        // Use reflection to access the map that holds custom readers inside ReadOptions.
        // The field name has changed across versions, so try the known possibilities.
        Field mapField;
        try {
            mapField = ReadOptions.class.getDeclaredField("customReaderClasses");
        } catch (NoSuchFieldException e) {
            // Fallback for older/newer versions where the field is named differently
            mapField = ReadOptions.class.getDeclaredField("customReaderClassMap");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaderMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(options);

        // Verify that the map contains the expected entry
        assertNotNull("customReaderClasses map should not be null", customReaderMap);
        assertTrue("customReaderClasses should contain the target class",
                customReaderMap.containsKey(targetClass));
        assertSame("customReaderClasses should map to the supplied custom reader",
                customReader, customReaderMap.get(targetClass));
    }
}
