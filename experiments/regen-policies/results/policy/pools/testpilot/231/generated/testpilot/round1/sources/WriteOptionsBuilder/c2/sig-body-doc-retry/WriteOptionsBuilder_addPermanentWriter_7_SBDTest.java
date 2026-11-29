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
public class WriteOptionsBuilder_addPermanentWriter_7_SBDTest {

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Obtain the private static BASE_WRITERS map via reflection
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Snapshot the original size so we can restore it later
        int originalSize = baseWriters.size();

        // Create a dummy writer that simply writes a constant JSON fragment.
        JsonWriter.JsonClassWriter dummyWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer, WriteOptions options) {
                // The actual content is irrelevant for the test – we just need a valid implementation.
                writer.write("{\"dummy\":true}");
            }
        };

        // Ensure the map does not already contain the test key
        assertFalse("Map should not already contain Number.class", baseWriters.containsKey(Number.class));

        // Call the method under test
        WriteOptionsBuilder.addPermanentWriter(Number.class, dummyWriter);

        // Verify that the map now contains the entry and its size increased by one
        assertTrue("Map should contain the newly added key", baseWriters.containsKey(Number.class));
        assertEquals("Map size should have increased by one", originalSize + 1, baseWriters.size());
        assertSame("Stored writer should be the same instance that was added", dummyWriter, baseWriters.get(Number.class));

        // Verify that a subclass (Integer) resolves to the same writer via isAssignableFrom logic
        JsonWriter.JsonClassWriter resolvedWriter = null;
        for (Map.Entry<Class<?>, JsonWriter.JsonClassWriter> entry : baseWriters.entrySet()) {
            if (entry.getKey().isAssignableFrom(Integer.class)) {
                resolvedWriter = entry.getValue();
                break;
            }
        }
        assertNotNull("A writer should be resolved for Integer.class via assignability", resolvedWriter);
        assertSame("Resolved writer for Integer.class should be the dummy writer", dummyWriter, resolvedWriter);

        // Clean up: remove the test entry to avoid side‑effects for other tests
        baseWriters.remove(Number.class);
        assertEquals("Map size should be restored to original after cleanup", originalSize, baseWriters.size());
    }
}
