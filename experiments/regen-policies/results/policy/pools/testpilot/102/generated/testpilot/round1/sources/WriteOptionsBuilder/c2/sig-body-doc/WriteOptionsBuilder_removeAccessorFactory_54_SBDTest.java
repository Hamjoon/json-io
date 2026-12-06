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
        // Arrange – create a builder and inject a known factory into its internal map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<String, AccessorFactory> factories = getAccessorFactoriesMap(builder);
        String factoryName = "myTestFactory";
        AccessorFactory testFactory = new GetMethodAccessorFactory();

        // put the factory directly (simulating a prior addAccessorFactory call)
        factories.put(factoryName, testFactory);
        assertTrue("Factory must be present before removal", factories.containsKey(factoryName));

        // Act – remove the factory using the public API
        builder.removeAccessorFactory(factoryName);

        // Assert – the factory is no longer present in the internal map
        assertFalse("Factory must be removed after removeAccessorFactory call", factories.containsKey(factoryName));
    }

    /**
     * Uses reflection to obtain the private {@code accessorFactories} map from a {@link WriteOptionsBuilder}
     * instance.
     *
     * @param builder the builder whose internal map is required
     * @return the map of accessor factories keyed by their names
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getAccessorFactoriesMap(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder has a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The "options" object (WriteOptions) contains a private field "accessorFactories"
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        return (Map<String, AccessorFactory>) factoriesField.get(options);
    }
}
