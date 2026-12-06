package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SBDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Create a builder and register a known accessor factory
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .accessorFactory("testFactory", new GetMethodAccessorFactory());

        // Use reflection to obtain the internal map of accessor factories
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Verify that the factory was added
        assertTrue("Factory should be present before removal", factories.containsKey("testFactory"));

        // Remove the factory using the method under test
        builder.removeAccessorFactory("testFactory");

        // Verify that the factory has been removed
        assertFalse("Factory should be removed after removeAccessorFactory call", factories.containsKey("testFactory"));
    }
}
