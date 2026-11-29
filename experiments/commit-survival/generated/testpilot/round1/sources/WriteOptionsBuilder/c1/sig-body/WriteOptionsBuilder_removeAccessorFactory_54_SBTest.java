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
        // Arrange: create a builder and inject a dummy accessor factory into its internal map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'accessorFactories' map inside the options object
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Put a mock factory into the map
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        factories.put("myFactory", mockFactory);

        // Verify the factory is present before removal
        assertTrue("Factory should be present before removal", factories.containsKey("myFactory"));

        // Act: remove the factory using the public API
        builder.removeAccessorFactory("myFactory");

        // Assert: the factory should no longer be present
        assertFalse("Factory should be removed", factories.containsKey("myFactory"));
    }
}
