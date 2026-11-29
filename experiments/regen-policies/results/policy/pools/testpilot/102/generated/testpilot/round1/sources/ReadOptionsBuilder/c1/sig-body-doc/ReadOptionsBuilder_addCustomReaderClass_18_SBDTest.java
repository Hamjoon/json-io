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

    // a simple dummy class used as the key for the custom reader map
    private static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // arrange – create a builder and a mock JsonClassReader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader<Dummy> mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // act – add the custom reader and capture the returned builder (should be the same instance)
        ReadOptionsBuilder returned = builder.addCustomReaderClass(Dummy.class, mockReader);
        ReadOptions options = builder.build();

        // assert – the builder returned is the same instance (fluent API)
        assertSame("addCustomReaderClass should return the same builder for chaining", builder, returned);

        // use reflection to obtain the private map that stores custom readers
        Field mapField = ReadOptions.class.getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader<?>> customMap =
                (Map<Class<?>, JsonReader.JsonClassReader<?>>) mapField.get(options);

        // the map must contain exactly one entry: Dummy.class -> mockReader
        assertNotNull("customReaderClasses map should not be null", customMap);
        assertEquals("customReaderClasses map should contain exactly one entry", 1, customMap.size());
        assertTrue("customReaderClasses map should contain the Dummy key", customMap.containsKey(Dummy.class));
        assertSame("customReaderClasses map should contain the supplied JsonClassReader",
                mockReader, customMap.get(Dummy.class));
    }
}
