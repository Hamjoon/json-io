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
 * Tests the {@code addCustomWrittenClasses} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_35_SBDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and a map with a mock writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, mockWriter);

        // Act – add the first map
        builder.addCustomWrittenClasses(firstMap);

        // Use reflection to obtain the internal customWrittenClasses map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field customMapField = options.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);

        // Assert – the map contains the entry we added
        assertThat(internalMap, Matchers.hasEntry(String.class, mockWriter));

        // Add a second map and verify that entries are merged, not replaced
        JsonWriter.JsonClassWriter anotherMock = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, anotherMock);

        builder.addCustomWrittenClasses(secondMap);

        // The internal map should now contain both entries
        assertThat(internalMap, Matchers.hasEntry(String.class, mockWriter));
        assertThat(internalMap, Matchers.hasEntry(Integer.class, anotherMock));
        assertEquals(2, internalMap.size());
    }
}
