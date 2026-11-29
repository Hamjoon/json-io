package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SBTest {

    // a simple dummy class to use as the key in the custom‑reader map
    private static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // arrange – create the builder and a mock JsonClassReader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);

        // act – add the custom reader and build the options object
        builder.addCustomReaderClass(Dummy.class, mockReader);
        // the builder creates a ReadOptions instance via the build() method
        ReadOptions options = builder.build();

        // assert – the internal map must contain the entry we added
        // the map is private, so we reach it via reflection
        java.lang.reflect.Field field = ReadOptions.class.getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> map =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(options);

        assertNotNull("customReaderClasses map should not be null", map);
        assertTrue("Map should contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("The stored reader must be the same instance we supplied",
                mockReader, map.get(Dummy.class));
    }
}
