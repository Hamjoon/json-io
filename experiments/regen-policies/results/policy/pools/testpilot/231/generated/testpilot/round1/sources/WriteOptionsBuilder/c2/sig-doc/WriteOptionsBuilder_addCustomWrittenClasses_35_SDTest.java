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
public class WriteOptionsBuilder_addCustomWrittenClasses_35_SDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create two dummy writers
        JsonWriter.JsonClassWriter writerForString = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writerForInteger = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // First map with one entry
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writerForString);

        // Second map with another entry
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writerForInteger);

        // Act – add both maps to the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomWrittenClasses(firstMap);
        builder.addCustomWrittenClasses(secondMap);

        // Use reflection to obtain the internal map that stores custom writers.
        // The field name in the actual library is "customWriters", but we also try the
        // alternative name "customWrittenClasses" for robustness.
        Field field;
        try {
            field = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        } catch (NoSuchFieldException e) {
            field = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
        }
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        // Assert – both entries are present and map to the correct writer instances
        assertNotNull("Internal custom writer map should not be null", internalMap);
        assertEquals("Map should contain exactly two entries", 2, internalMap.size());
        assertSame("String.class should map to the writer we supplied",
                writerForString, internalMap.get(String.class));
        assertSame("Integer.class should map to the writer we supplied",
                writerForInteger, internalMap.get(Integer.class));
    }
}
