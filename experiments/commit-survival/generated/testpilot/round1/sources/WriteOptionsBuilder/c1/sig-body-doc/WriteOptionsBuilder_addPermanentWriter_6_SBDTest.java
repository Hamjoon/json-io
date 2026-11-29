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
     * Verify that a custom writer added via {@code addPermanentWriter} is stored in the
     * internal static map (BASE_WRITERS) and can be retrieved later.
     */
    @Test
    public void testAddPermanentWriter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a dummy class and a dummy writer implementation
        // -----------------------------------------------------------------
        class Dummy {}

        JsonWriter.JsonClassWriter dummyWriter = (obj, jsonWriter, options) -> {
            // No‑op writer – we only care that the instance is stored correctly.
        };

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, dummyWriter);

        // -----------------------------------------------------------------
        // Assert – the writer is present in the private static BASE_WRITERS map
        // -----------------------------------------------------------------
        // Access the private static field BASE_WRITERS via reflection
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        assertNotNull("BASE_WRITERS map should not be null", baseWriters);
        assertTrue("BASE_WRITERS should contain the Dummy class after addPermanentWriter",
                baseWriters.containsKey(Dummy.class));
        assertSame("The stored writer should be the same instance that was added",
                dummyWriter, baseWriters.get(Dummy.class));

        // -----------------------------------------------------------------
        // Clean‑up – remove the entry so other tests are not affected
        // -----------------------------------------------------------------
        baseWriters.remove(Dummy.class);
    }
}
