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
public class WriteOptionsBuilder_addCustomWrittenClasses_35_STest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and a mock JsonClassWriter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act: add the custom map to the builder
        builder.addCustomWrittenClasses(customMap);

        // Use reflection to obtain the private field that stores the custom writers
        Field field = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        // Assert: the internal map contains the entry we added
        assertNotNull("Internal customWrittenClasses map should not be null", internalMap);
        assertTrue("Internal map should contain String.class as a key", internalMap.containsKey(String.class));
        assertSame("The stored writer should be the same instance we supplied", mockWriter, internalMap.get(String.class));

        // Additionally verify that adding another map merges correctly
        JsonWriter.JsonClassWriter anotherMock = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, anotherMock);
        builder.addCustomWrittenClasses(secondMap);

        // Refresh the field value (the same map instance is used, but we read again for clarity)
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> refreshedMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        assertEquals("Map should now contain two entries", 2, refreshedMap.size());
        assertSame("Integer.class writer should be the second mock", anotherMock, refreshedMap.get(Integer.class));
    }
}
