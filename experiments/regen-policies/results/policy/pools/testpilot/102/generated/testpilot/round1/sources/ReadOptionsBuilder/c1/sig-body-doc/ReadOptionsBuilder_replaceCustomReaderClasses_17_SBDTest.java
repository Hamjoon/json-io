package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SBDTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Create two distinct mock JsonClassReader instances
        JsonReader.JsonClassReader reader1 = org.mockito.Mockito.mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader reader2 = org.mockito.Mockito.mock(JsonReader.JsonClassReader.class);

        // First map – will be cleared by the second call
        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, reader1);

        // Second map – the one that should finally be present
        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, reader2);

        // Build the options, invoking replaceCustomReaderClasses twice
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(firstMap);   // initial set
        builder.replaceCustomReaderClasses(secondMap); // should replace the first

        // Obtain the built ReadOptions instance
        Object readOptions = builder.build(); // the concrete type is ReadOptions (package‑private)

        // Use reflection to access the private field that stores the custom readers
        Field customReadersField = readOptions.getClass().getDeclaredField("customReaderClasses");
        customReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> actualMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) customReadersField.get(readOptions);

        // Verify that only the second map's entry is present
        assertEquals("Custom reader map should contain exactly one entry after replacement", 1, actualMap.size());
        assertTrue("Map should contain Integer.class as key", actualMap.containsKey(Integer.class));
        assertSame("The stored reader should be the second mock", reader2, actualMap.get(Integer.class));
        assertFalse("Map should no longer contain the first key (String.class)", actualMap.containsKey(String.class));
    }
}
