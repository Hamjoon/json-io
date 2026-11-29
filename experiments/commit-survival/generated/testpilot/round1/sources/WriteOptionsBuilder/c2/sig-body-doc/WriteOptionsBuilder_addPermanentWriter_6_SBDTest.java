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
public class WriteOptionsBuilder_addPermanentWriter_6_SBDTest {

    /**
     * Verifies that a permanent writer added via {@code addPermanentWriter}
     * is stored in the internal {@code BASE_WRITERS} map and can be retrieved
     * for the exact class key that was supplied.
     */
    @Test
    public void testAddPermanentWriter() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // Choose a class to associate a custom writer with.
        Class<?> targetClass = java.util.ArrayList.class;

        // Create a simple JsonClassWriter implementation.
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                // No‑op writer – we only care that the instance is stored.
            }
        };

        // Access the private static BASE_WRITERS map via reflection.
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Ensure a clean state for the test class key.
        baseWriters.remove(targetClass);
        assertNull("Pre‑condition: map must not contain the test key", baseWriters.get(targetClass));

        // --- Act -------------------------------------------------------------
        WriteOptionsBuilder.addPermanentWriter(targetClass, dummyWriter);

        // --- Assert ----------------------------------------------------------
        JsonWriter.JsonClassWriter storedWriter = baseWriters.get(targetClass);
        assertNotNull("Writer should be stored in BASE_WRITERS after addPermanentWriter", storedWriter);
        assertSame("Stored writer must be the exact instance that was added", dummyWriter, storedWriter);
    }
}
