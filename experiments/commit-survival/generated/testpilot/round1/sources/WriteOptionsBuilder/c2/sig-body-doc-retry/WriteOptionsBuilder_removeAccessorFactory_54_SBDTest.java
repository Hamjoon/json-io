package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SBDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and register a mock accessor factory under a known name
        // The WriteOptionsBuilder in this version does not provide a static builder() method,
        // so we instantiate it directly via its public constructor.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // The public API to add a factory (the exact name is “addAccessorFactory” in json‑io)
        builder.addAccessorFactory(factoryName, mockFactory);

        // Use reflection to obtain the internal map that stores the factories
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Verify that the factory was indeed added
        assertTrue("Factory should be present after addition", factories.containsKey(factoryName));

        // Act – remove the factory by name
        builder.removeAccessorFactory(factoryName);

        // Assert – the factory is no longer present
        assertFalse("Factory should be removed after removeAccessorFactory call", factories.containsKey(factoryName));

        // Also verify that removing a non‑existent factory does not throw and leaves the map unchanged
        int sizeAfterRemoval = factories.size();
        builder.removeAccessorFactory("nonExistentFactory");
        assertEquals("Map size should stay the same when removing a non‑existent factory",
                     sizeAfterRemoval, factories.size());
    }
}
