package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Create a mock AccessorFactory (no need to stub any methods)
        AccessorFactory mockFactory = mock(AccessorFactory.class);

        // Add the mock factory to the builder with a known name
        String factoryName = "testFactory";
        builder.addAccessorFactory(factoryName, mockFactory);

        // Use reflection to obtain the internal list of factories
        Field factoriesField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<AccessorFactory> factories = (List<AccessorFactory>) factoriesField.get(builder);

        // Verify the factory is present before removal
        assertTrue("Factory should be present before removal", factories.contains(mockFactory));

        // Remove the factory by name
        builder.removeAccessorFactory(factoryName);

        // Verify the factory has been removed
        assertFalse("Factory should be removed after removeAccessorFactory call", factories.contains(mockFactory));

        // Removing a non‑existent factory name should leave the list unchanged (no exception)
        int sizeAfterRemoval = factories.size();
        builder.removeAccessorFactory("nonExistentFactory");
        assertEquals("Removing a non‑existent factory should not change the list size",
                sizeAfterRemoval, factories.size());
    }
}
