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
public class WriteOptionsBuilder_addCustomWrittenClasses_33_SDTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a dummy JsonClassWriter that simply writes a constant string.
        JsonWriter.JsonClassWriter dummyWriter = (obj, jsonWriter, options) -> jsonWriter.writeString("dummy");

        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, dummyWriter);

        // Act – add the custom map to a fresh builder.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addCustomWrittenClasses(customMap);

        // Assert – the method returns the same builder (fluent API).
        assertSame("addCustomWrittenClasses should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores custom writers.
        Field field = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);

        // Verify that the internal map now contains the entry we added.
        assertNotNull("Internal customWrittenClasses map should not be null", internalMap);
        assertTrue("Internal map should contain the String class key", internalMap.containsKey(String.class));
        assertSame("The stored writer should be the same instance we supplied",
                dummyWriter, internalMap.get(String.class));
    }
}
