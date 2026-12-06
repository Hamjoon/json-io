package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_SBDTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myFactory";

        // Act: add the mock factory to the builder
        builder.addAccessorFactory(factoryName, mockFactory);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'accessorFactories' map
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesMap = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Assert: the map contains the factory under the given name and the stored instance is the mock
        assertNotNull("Accessor factories map should not be null", factoriesMap);
        assertTrue("Factory name should be present in the map", factoriesMap.containsKey(factoryName));
        assertSame("Stored factory should be the same instance that was added", mockFactory, factoriesMap.get(factoryName));
    }
}
