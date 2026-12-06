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
public class WriteOptionsBuilder_addCustomWrittenClasses_31_SDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange: create a builder and a mock JsonClassWriter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act: add the custom map to the builder
        builder.addCustomWrittenClasses(customMap);

        // Assert: the internal customWriters map now contains the entry
        Field field = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        assertNotNull("Internal customWriters map should not be null", internalMap);
        assertTrue("Internal map should contain the String class key", internalMap.containsKey(String.class));
        assertSame("The writer stored in the internal map should be the mock writer",
                mockWriter, internalMap.get(String.class));
    }
}
