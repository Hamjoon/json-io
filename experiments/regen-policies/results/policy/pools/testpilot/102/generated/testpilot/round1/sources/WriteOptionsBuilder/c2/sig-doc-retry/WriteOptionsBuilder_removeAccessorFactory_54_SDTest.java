package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SDTest {

    /**
     * Helper that extracts the internal {@code Map<String, AccessorFactory>} from either a
     * {@link WriteOptionsBuilder} or a {@link WriteOptions} instance.  The field name has changed
     * between library versions (e.g. {@code accessorFactories} vs {@code accessorFactoryMap}),
     * so we try both names and fall back to the {@code WriteOptions} object if necessary.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getAccessorFactoryMap(Object source) throws Exception {
        Class<?> cls = source.getClass();

        // First try the field name used in older versions.
        try {
            Field f = cls.getDeclaredField("accessorFactories");
            f.setAccessible(true);
            return (Map<String, AccessorFactory>) f.get(source);
        } catch (NoSuchFieldException ignored) {
        }

        // Then try the name used in newer versions.
        try {
            Field f = cls.getDeclaredField("accessorFactoryMap");
            f.setAccessible(true);
            return (Map<String, AccessorFactory>) f.get(source);
        } catch (NoSuchFieldException ignored) {
        }

        // If we are dealing with the builder, the map lives inside the built WriteOptions.
        // Build a WriteOptions instance and recurse.
        try {
            Method buildMethod = cls.getMethod("build");
            Object writeOptions = buildMethod.invoke(source);
            return getAccessorFactoryMap(writeOptions);
        } catch (NoSuchMethodException e) {
            // No build method – give up with a clear error.
            throw new NoSuchFieldException(
                    "Unable to locate accessor factory map in class " + cls.getName());
        }
    }

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and register a named accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String factoryName = "myGetMethodFactory";
        AccessorFactory factory = new GetMethodAccessorFactory();
        builder.addAccessorFactory(factoryName, factory);

        // Verify the factory was added (using reflection to peek at the internal map)
        Map<String, AccessorFactory> accessorFactories = getAccessorFactoryMap(builder);
        assertTrue("Factory should be present after addition", accessorFactories.containsKey(factoryName));
        assertSame("Stored factory should be the one we added", factory, accessorFactories.get(factoryName));

        // Act – remove the factory by name
        WriteOptionsBuilder returnedBuilder = builder.removeAccessorFactory(factoryName);

        // Verify the fluent API returns the same builder instance
        assertSame("removeAccessorFactory should return the same builder for chaining", builder, returnedBuilder);

        // Verify the factory is no longer present
        accessorFactories = getAccessorFactoryMap(builder); // re‑fetch in case the map reference changed
        assertFalse("Factory should be removed after removeAccessorFactory call", accessorFactories.containsKey(factoryName));

        // Act – attempt to remove a non‑existent factory (should be a no‑op, not throw)
        builder.removeAccessorFactory("nonExistentFactory");

        // No exception means the method handled the missing entry gracefully
    }
}
