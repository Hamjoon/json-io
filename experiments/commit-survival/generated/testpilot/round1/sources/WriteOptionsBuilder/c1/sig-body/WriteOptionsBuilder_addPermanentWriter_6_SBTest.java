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
public class WriteOptionsBuilder_addPermanentWriter_6_SBTest {

    /** Simple class used as a key for the permanent writer map. */
    private static class Dummy {}

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Obtain the private static BASE_WRITERS map via reflection.
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Ensure a clean state for the test key.
        baseWriters.remove(Dummy.class);

        // First writer instance.
        JsonWriter.JsonClassWriter writer1 = (obj, jsonWriter) -> {
            // No‑op writer for testing.
        };

        // Add the first writer and verify it is stored.
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer1);
        assertSame("BASE_WRITERS should contain the writer just added",
                writer1, baseWriters.get(Dummy.class));

        // Second writer instance – should replace the first one.
        JsonWriter.JsonClassWriter writer2 = (obj, jsonWriter) -> {
            // Different no‑op writer.
        };

        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer2);
        assertSame("BASE_WRITERS should replace the previous writer with the new one",
                writer2, baseWriters.get(Dummy.class));

        // Clean up after ourselves so other tests are not affected.
        baseWriters.remove(Dummy.class);
    }
}
