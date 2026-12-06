package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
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
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_34_SDTest {

    // Simple POJO used for serialization
    public static class Dummy {
        public String value = "original";
    }

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange – a flag that will be set when our custom writer is invoked
        AtomicBoolean writerInvoked = new AtomicBoolean(false);

        // JsonClassWriter is not a functional interface, so we implement it anonymously
        JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                writerInvoked.set(true);
            }
        };

        // Build the WriteOptionsBuilder and add the custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addCustomWrittenClass(Dummy.class, customWriter);

        // -----------------------------------------------------------------
        // 1) Verify that the internal map now contains the class → writer entry
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(builder);

        assertNotNull("Custom writers map should not be null", customMap);
        assertTrue("Custom writers map should contain Dummy.class",
                customMap.containsKey(Dummy.class));
        assertSame("The stored writer should be the one we supplied",
                customWriter, customMap.get(Dummy.class));

        // -----------------------------------------------------------------
        // 2) Verify that the writer is actually used during serialization
        // -----------------------------------------------------------------
        Dummy dummy = new Dummy();

        // JsonWriter.objectToJson(Object, WriteOptions) is the correct API
        String json = JsonWriter.objectToJson(dummy, builder.build());

        assertTrue("Custom writer should have been invoked during serialization",
                writerInvoked.get());

        // The JSON produced by the custom writer is not defined here (our writer does nothing),
        // but we can still assert that serialization succeeded and returned a non‑null string.
        assertNotNull("Serialization result should not be null", json);
    }
}
