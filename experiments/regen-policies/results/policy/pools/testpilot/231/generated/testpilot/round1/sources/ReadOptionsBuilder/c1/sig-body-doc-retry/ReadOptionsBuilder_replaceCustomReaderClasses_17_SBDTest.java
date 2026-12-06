package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SBDTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // first map with a dummy entry
        Map<Class<?>, JsonReader.JsonClassReader> first = new HashMap<>();
        JsonReader.JsonClassReader stringReader = org.mockito.Mockito.mock(JsonReader.JsonClassReader.class);
        first.put(String.class, stringReader);

        // second map with a different dummy entry
        Map<Class<?>, JsonReader.JsonClassReader> second = new HashMap<>();
        JsonReader.JsonClassReader integerReader = org.mockito.Mockito.mock(JsonReader.JsonClassReader.class);
        second.put(Integer.class, integerReader);

        // Build the options, calling replaceCustomReaderClasses twice
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(first);   // set first map
        builder.replaceCustomReaderClasses(second); // replace with second map

        // Verify the builder now holds only the second map's entry.
        // The field that stores the map lives inside ReadOptionsBuilder, not ReadOptions.
        Field field = ReadOptionsBuilder.class.getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> actual =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(builder);

        // Verify that only the second map's entry is present
        assertEquals("customReaderClasses should contain exactly one entry after replacement", 1, actual.size());
        assertTrue("customReaderClasses should contain Integer.class as key", actual.containsKey(Integer.class));
        assertSame("The stored reader should be the one supplied in the second map", integerReader, actual.get(Integer.class));
        assertFalse("customReaderClasses should no longer contain the first map's key", actual.containsKey(String.class));

        // Build the ReadOptions to ensure the builder still works (no further assertions needed here)
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should be built successfully", options);
    }
}
