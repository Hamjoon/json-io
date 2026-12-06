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

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentWriter_7_SBTest {

    /**
     * Verifies that {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}
     * stores the supplied writer in the internal {@code BASE_WRITERS} map and that the map can be
     * cleaned up after the test to avoid side‑effects for other tests.
     */
    @Test
    public void testAddPermanentWriter() throws Exception {
        // ----------------------------------------------------------------------
        // Arrange – obtain the private static BASE_WRITERS map via reflection
        // ----------------------------------------------------------------------
        Field baseWritersField = WriteOptionsBuilder.class.getDeclaredField("BASE_WRITERS");
        baseWritersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> baseWriters =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) baseWritersField.get(null);

        // Use a distinct test class as the key
        class Dummy {}
        Class<?> key = Dummy.class;

        // Ensure a clean state before the test
        JsonWriter.JsonClassWriter previous = baseWriters.remove(key);

        // ----------------------------------------------------------------------
        // Act – add a permanent writer for the Dummy class
        // ----------------------------------------------------------------------
        JsonWriter.JsonClassWriter writer = (JsonWriter.JsonClassWriter) Proxy.newProxyInstance(
                JsonWriter.JsonClassWriter.class.getClassLoader(),
                new Class[]{JsonWriter.JsonClassWriter.class},
                (proxy, method, args) -> null); // no‑op implementation

        WriteOptionsBuilder.addPermanentWriter(key, writer);

        // ----------------------------------------------------------------------
        // Assert – the map now contains the writer we added
        // ----------------------------------------------------------------------
        assertTrue("BASE_WRITERS should contain the key after addPermanentWriter", baseWriters.containsKey(key));
        assertSame("The stored writer must be the same instance that was added", writer, baseWriters.get(key));

        // ----------------------------------------------------------------------
        // Cleanup – restore original state to keep test isolation
        // ----------------------------------------------------------------------
        baseWriters.remove(key);
        if (previous != null) {
            baseWriters.put(key, previous);
        }
    }
}
