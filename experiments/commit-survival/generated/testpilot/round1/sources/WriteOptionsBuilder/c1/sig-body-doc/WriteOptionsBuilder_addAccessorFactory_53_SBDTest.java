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

        // Act: add the factory under a specific name
        WriteOptionsBuilder returned = builder.addAccessorFactory("myFactory", mockFactory);

        // Assert: the builder returns itself for chaining
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, locate the 'accessorFactories' map
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesMap = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Verify that the map now contains the added factory under the correct key
        assertTrue("Factory map should contain the added key", factoriesMap.containsKey("myFactory"));
        assertSame("Factory map should contain the exact factory instance that was added",
                mockFactory, factoriesMap.get("myFactory"));

        // Add a second factory to ensure the map can hold multiple entries
        AccessorFactory secondFactory = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("secondFactory", secondFactory);
        assertTrue("Factory map should contain the second key", factoriesMap.containsKey("secondFactory"));
        assertSame("Factory map should contain the exact second factory instance",
                secondFactory, factoriesMap.get("secondFactory"));
    }
}
