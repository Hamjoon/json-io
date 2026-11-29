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
public class WriteOptionsBuilder_setCustomWrittenClasses_30_SBTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and populate it with an initial custom class writer map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, JsonWriter.JsonClassWriter> initialMap = new HashMap<>();
        JsonWriter.JsonClassWriter stringWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        initialMap.put(String.class, stringWriter);
        builder.setCustomWrittenClasses(initialMap);

        // Act – set a new map; the old entries must be cleared
        Map<Class<?>, JsonWriter.JsonClassWriter> newMap = new HashMap<>();
        JsonWriter.JsonClassWriter integerWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        newMap.put(Integer.class, integerWriter);
        builder.setCustomWrittenClasses(newMap);

        // Assert – use reflection to inspect the internal state of the builder
        // 1. Obtain the private 'options' field from WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. From the options object, obtain the private 'customWrittenClasses' map
        Field customMapField = options.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // 3. Verify that the map now contains only the new entry
        assertEquals("customWrittenClasses should contain exactly one entry after replacement",
                1, customMap.size());
        assertTrue("customWrittenClasses should contain Integer.class as key",
                customMap.containsKey(Integer.class));
        assertSame("The stored writer for Integer.class should be the one we supplied",
                integerWriter, customMap.get(Integer.class));
        assertFalse("customWrittenClasses should no longer contain the previous String.class entry",
                customMap.containsKey(String.class));
    }
}
