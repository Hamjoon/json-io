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
public class ReadOptionsBuilder_addCustomReaderClass_18_SBDTest {

    /** Simple dummy class used as a key for the custom reader map. */
    public static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // Arrange: create a builder and a mock JsonClassReader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader<Dummy> mockReader = (JsonReader.JsonClassReader<Dummy>) Mockito.mock(JsonReader.JsonClassReader.class);

        // Act: add the custom reader and build the options
        builder.addCustomReaderClass(Dummy.class, mockReader);
        Object readOptions = builder.build();   // build() returns the immutable ReadOptions instance

        // Assert: the internal customReaderClasses map contains the entry we added
        // The field is private; use reflection to obtain it.
        Field mapField = readOptions.getClass().getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader<?>> map = (Map<Class<?>, JsonReader.JsonClassReader<?>>) mapField.get(readOptions);

        assertNotNull("customReaderClasses map should not be null", map);
        assertTrue("Map should contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("The stored reader should be the mock we supplied", mockReader, map.get(Dummy.class));
    }
}
