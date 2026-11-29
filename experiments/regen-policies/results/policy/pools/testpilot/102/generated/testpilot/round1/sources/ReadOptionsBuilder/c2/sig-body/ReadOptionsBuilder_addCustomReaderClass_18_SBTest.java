package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SBTest {

    // a simple dummy class to use as the key in the custom‑reader map
    private static class Dummy {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // arrange – create builder and a mock JsonClassReader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader<Dummy> mockReader = (JsonReader.JsonClassReader<Dummy>) Mockito.mock(JsonReader.JsonClassReader.class);

        // act – add the custom reader and build the options
        builder.addCustomReaderClass(Dummy.class, mockReader);
        ReadOptions options = builder.build();

        // assert – the internal map must contain the entry we added
        // the map is private; obtain it via reflection
        Field mapField = ReadOptions.class.getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader<?>> map =
                (Map<Class<?>, JsonReader.JsonClassReader<?>>) mapField.get(options);

        assertNotNull("customReaderClasses map should not be null", map);
        assertTrue("Map should contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("The stored reader must be the same instance that was added",
                mockReader, map.get(Dummy.class));
    }
}
