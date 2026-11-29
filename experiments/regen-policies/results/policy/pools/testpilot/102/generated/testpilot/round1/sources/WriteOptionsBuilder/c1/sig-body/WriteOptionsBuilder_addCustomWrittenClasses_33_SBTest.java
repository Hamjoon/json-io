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
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_33_SBTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and two mock JsonClassWriter instances
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writer1);

        // Act: add the first map
        builder.addCustomWrittenClasses(firstMap);

        // Use reflection to obtain the internal customWrittenClasses map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customMapField = options.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // Assert: the map contains the first entry
        assertNotNull("customWrittenClasses map should not be null after first addition", customMap);
        assertEquals("Map should contain exactly one entry after first addition", 1, customMap.size());
        assertSame("Writer for String.class should be the one we added", writer1, customMap.get(String.class));

        // Arrange: second map with a different class
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writer2);

        // Act: add the second map (should merge with the existing map)
        builder.addCustomWrittenClasses(secondMap);

        // Re‑fetch the map (the same instance is expected, but we read again for safety)
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> mergedMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // Assert: both entries are present
        assertEquals("Map should contain two entries after merging", 2, mergedMap.size());
        assertSame("Writer for String.class should remain unchanged", writer1, mergedMap.get(String.class));
        assertSame("Writer for Integer.class should be the one we added", writer2, mergedMap.get(Integer.class));
    }
}
