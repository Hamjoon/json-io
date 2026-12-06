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
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_32_SDTest {

    // a simple dummy class used as the key for the custom writer
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // arrange – create a mock JsonClassWriter
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // act – add the custom writer via the builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(Dummy.class, mockWriter);
        WriteOptions options = builder.build();

        // assert – the builder should be returned for chaining
        assertSame("addCustomWrittenClass should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // The WriteOptions class does not expose the custom writers map.
        // In the current implementation the map lives inside WriteOptionsBuilder,
        // so we inspect that field instead of the WriteOptions instance.
        // -----------------------------------------------------------------
        Field customWritersField = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        customWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) customWritersField.get(builder);

        assertNotNull("customWriters map should not be null", customWriters);
        assertThat("customWriters should contain the Dummy class",
                customWriters.keySet(), Matchers.hasItem(Dummy.class));
        assertSame("The stored writer must be the same instance that was supplied",
                mockWriter, customWriters.get(Dummy.class));
    }
}
