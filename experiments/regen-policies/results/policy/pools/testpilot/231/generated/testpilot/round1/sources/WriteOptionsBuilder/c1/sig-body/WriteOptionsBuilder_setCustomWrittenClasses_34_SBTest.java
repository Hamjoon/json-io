package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#setCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_34_SBTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and populate it with an initial custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // first custom writer for String.class
        JsonWriter.JsonClassWriter stringWriter = (obj, jsonWriter, options) -> jsonWriter.writeString("string");
        Map<Class<?>, JsonWriter.JsonClassWriter> initialMap = new HashMap<>();
        initialMap.put(String.class, stringWriter);
        builder.setCustomWrittenClasses(initialMap); // set initial map

        // Act – set a new map that should replace the previous one
        JsonWriter.JsonClassWriter integerWriter = (obj, jsonWriter, options) -> jsonWriter.writeNumber(42);
        Map<Class<?>, JsonWriter.JsonClassWriter> newMap = new HashMap<>();
        newMap.put(Integer.class, integerWriter);
        builder.setCustomWrittenClasses(newMap); // replace with new map

        // Assert – use reflection to inspect the internal WriteOptions.customWrittenClasses map
        // 1. Obtain the private 'options' field from WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // 2. Obtain the private 'customWrittenClasses' field from WriteOptions
        Field customMapField = writeOptions.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> actualMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(writeOptions);

        // Verify that the map now contains only the Integer entry and not the previous String entry
        assertEquals("Custom written classes map should contain exactly one entry", 1, actualMap.size());
        assertTrue("Map should contain Integer.class as key", actualMap.containsKey(Integer.class));
        assertFalse("Map should no longer contain String.class as key", actualMap.containsKey(String.class));

        // Verify that the stored writer is the same instance we supplied
        assertSame("Stored writer should be the same instance supplied in newMap",
                integerWriter, actualMap.get(Integer.class));
    }
}
