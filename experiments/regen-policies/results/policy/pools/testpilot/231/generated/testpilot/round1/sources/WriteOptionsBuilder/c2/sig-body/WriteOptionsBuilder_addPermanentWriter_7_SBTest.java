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
 * Tests for {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_SBTest {

    /** Simple class used as a key for the permanent writer map. */
    private static class DummyClass {}

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Obtain the private static BASE_WRITERS map via reflection.
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Ensure a clean state for the test key.
        baseWriters.remove(DummyClass.class);

        // Create a dummy JsonClassWriter implementation.
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                // No‑op writer – we only care that the instance is stored.
            }
        };

        // Call the method under test.
        WriteOptionsBuilder.addPermanentWriter(DummyClass.class, dummyWriter);

        // Verify that the writer was added to the map.
        assertTrue("BASE_WRITERS should contain the DummyClass key after addPermanentWriter",
                baseWriters.containsKey(DummyClass.class));
        assertSame("The stored writer should be the same instance that was added",
                dummyWriter, baseWriters.get(DummyClass.class));

        // Clean up – remove the entry so other tests are not affected.
        baseWriters.remove(DummyClass.class);
    }
}
