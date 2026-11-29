package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceCustomReaderClasses_17_SBTest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – two different custom readers
        JsonReader.JsonClassReader reader1 = Mockito.mock(JsonReader.JsonClassReader.class);
        JsonReader.JsonClassReader reader2 = Mockito.mock(JsonReader.JsonClassReader.class);

        Map<Class<?>, JsonReader.JsonClassReader> firstMap = new HashMap<>();
        firstMap.put(String.class, reader1);

        Map<Class<?>, JsonReader.JsonClassReader> secondMap = new HashMap<>();
        secondMap.put(Integer.class, reader2);

        // Act – first set, then replace
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned1 = builder.replaceCustomReaderClasses(firstMap);
        ReadOptionsBuilder returned2 = builder.replaceCustomReaderClasses(secondMap);

        // Assert – the builder itself is returned (fluent API)
        assertSame("replaceCustomReaderClasses should return the same builder instance", builder, returned1);
        assertSame("replaceCustomReaderClasses should return the same builder instance", builder, returned2);

        // Use reflection to inspect the internal options.customReaderClasses map
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customMapField = options.getClass().getDeclaredField("customReaderClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) customMapField.get(options);

        // The map should contain only the second entry
        assertEquals("customReaderClasses should contain exactly one entry after replacement", 1, customMap.size());
        assertTrue("customReaderClasses should contain Integer.class key", customMap.containsKey(Integer.class));
        assertSame("customReaderClasses should map Integer.class to reader2", reader2, customMap.get(Integer.class));
        assertFalse("customReaderClasses should no longer contain String.class key", customMap.containsKey(String.class));
    }
}
