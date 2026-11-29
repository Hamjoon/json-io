package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_31_SBTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and a mock JsonClassWriter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Obtain the internal options object and the customWrittenClasses map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customMapField = options.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // Record the initial size (the builder may ship with default entries)
        int initialSize = internalMap.size();

        // Act – add the first map
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writer1);
        builder.addCustomWrittenClasses(firstMap);

        // Assert – the map now contains the new entry and its size increased by one
        assertEquals(initialSize + 1, internalMap.size());
        assertSame(writer1, internalMap.get(String.class));

        // Act – add a second map and verify merging behaviour
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writer2);
        builder.addCustomWrittenClasses(secondMap);

        // The internal map should now contain both new entries and its size increased by two
        assertEquals(initialSize + 2, internalMap.size());
        assertSame(writer1, internalMap.get(String.class));
        assertSame(writer2, internalMap.get(Integer.class));
    }
}
