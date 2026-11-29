package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and register a named accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String factoryName = "myGetMethodFactory";
        AccessorFactory factory = new GetMethodAccessorFactory();
        builder.addAccessorFactory(factoryName, factory);

        // Use reflection to obtain the internal map that stores the factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories = (Map<String, AccessorFactory>) mapField.get(builder);

        // Verify the factory was added
        assertTrue("Factory should be present after addition", accessorFactories.containsKey(factoryName));
        assertSame("Stored factory should be the one we added", factory, accessorFactories.get(factoryName));

        // Act – remove the factory by name
        WriteOptionsBuilder returnedBuilder = builder.removeAccessorFactory(factoryName);

        // Verify the fluent API returns the same builder instance
        assertSame("removeAccessorFactory should return the same builder for chaining", builder, returnedBuilder);

        // Verify the factory is no longer present
        assertFalse("Factory should be removed after removeAccessorFactory call", accessorFactories.containsKey(factoryName));

        // Act – attempt to remove a non‑existent factory (should be a no‑op, not throw)
        builder.removeAccessorFactory("nonExistentFactory");

        // No exception means the method handled the missing entry gracefully
    }
}
