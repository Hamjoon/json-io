package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_56_SBTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and register a custom accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String factoryName = "myTestFactory";
        AccessorFactory factory = new GetMethodAccessorFactory();
        builder.addAccessorFactory(factoryName, factory);

        // Use reflection to obtain the internal map of accessor factories
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories = (Map<String, AccessorFactory>) mapField.get(options);

        // Verify that the factory was successfully added
        assertTrue("Factory should be present before removal", accessorFactories.containsKey(factoryName));

        // Act: remove the factory using the method under test
        builder.removeAccessorFactory(factoryName);

        // Assert: the factory is no longer present in the internal map
        assertFalse("Factory should be removed", accessorFactories.containsKey(factoryName));
    }
}
