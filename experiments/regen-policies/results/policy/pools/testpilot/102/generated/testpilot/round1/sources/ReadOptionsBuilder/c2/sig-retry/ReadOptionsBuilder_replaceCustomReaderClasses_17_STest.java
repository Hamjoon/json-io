package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_STest {

    /**
     * Helper that extracts the {@code customReaderClasses} map from a {@link ReadOptions}
     * instance via reflection. The library does not expose a public accessor for this
     * map, so the test uses reflection to verify the internal state.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonReader.JsonClassReader> getCustomReaderMap(ReadOptions options) {
        try {
            Field f = ReadOptions.class.getDeclaredField("customReaderClasses");
            f.setAccessible(true);
            return (Map<Class<?>, JsonReader.JsonClassReader>) f.get(options);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access customReaderClasses field in ReadOptions", e);
        }
    }

    @Test
    public void testReplaceCustomReaderClasses() {
        // create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // first custom reader map
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        JsonReader.JsonClassReader reader1 = Mockito.mock(JsonReader.JsonClassReader.class);
        firstMap.put(Integer.class, reader1);

        // replaceCustomReaderClasses should return the same builder (fluent API)
        ReadOptionsBuilder returnedBuilder = builder.replaceCustomReaderClasses(firstMap);
        assertSame("replaceCustomReaderClasses must return the same builder instance", builder, returnedBuilder);

        // build options and verify the map was stored
        ReadOptions opts1 = builder.build();
        assertNotNull("ReadOptions must not be null", opts1);
        Map<Class<?>, JsonReader.JsonClassReader> map1 = getCustomReaderMap(opts1);
        assertEquals("Custom reader map should contain exactly one entry", 1, map1.size());
        assertSame("The stored reader must be the one supplied", reader1, map1.get(Integer.class));

        // second custom reader map – should replace the first one entirely
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        JsonReader.JsonClassReader reader2 = Mockito.mock(JsonReader.JsonClassReader.class);
        secondMap.put(String.class, reader2);

        builder.replaceCustomReaderClasses(secondMap);
        ReadOptions opts2 = builder.build();

        // verify replacement
        Map<Class<?>, JsonReader.JsonClassReader> map2 = getCustomReaderMap(opts2);
        assertEquals("After replacement the map should contain exactly one entry", 1, map2.size());
        assertNull("Old entry must be removed after replacement", map2.get(Integer.class));
        assertSame("New entry must be present after replacement", reader2, map2.get(String.class));
    }
}
