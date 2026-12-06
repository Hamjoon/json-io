package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SBTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object there is a Map<String, AccessorFactory> called 'accessorFactories'
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Verify the map is initially non‑null
        assertNotNull("accessorFactories map should be instantiated", factories);

        // Insert a mock factory with a known name
        String factoryName = "testFactory";
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        factories.put(factoryName, mockFactory);

        // Ensure the factory is present before removal
        assertTrue("Factory should be present before removal", factories.containsKey(factoryName));

        // Call the method under test
        builder.removeAccessorFactory(factoryName);

        // Verify the factory has been removed
        assertFalse("Factory should be removed after removeAccessorFactory call", factories.containsKey(factoryName));
    }
}
