package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_56_SBDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, locate the 'accessorFactories' map
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Prepare a dummy factory and add it directly to the map
        AccessorFactory dummyFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "dummyFactory";
        factories.put(factoryName, dummyFactory);

        // Verify the factory is present before removal
        assertTrue("Factory should be present before removal", factories.containsKey(factoryName));

        // Invoke the method under test
        builder.removeAccessorFactory(factoryName);

        // Verify the factory has been removed
        assertFalse("Factory should be removed after calling removeAccessorFactory", factories.containsKey(factoryName));
    }
}
