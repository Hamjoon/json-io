package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_STest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange – create a builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myMockFactory";

        // Act – add the factory and build the WriteOptions
        WriteOptionsBuilder returnedBuilder = builder.addAccessorFactory(factoryName, mockFactory);
        // the method should be fluent
        assertSame("addAccessorFactory should return the same builder instance", builder, returnedBuilder);

        // Build the options object that should now contain the factory
        WriteOptions options = builder.build();

        // Use reflection to obtain the private accessor factories map from WriteOptions.
        // The field name has changed in recent versions; try the known possibilities.
        Field mapField;
        try {
            mapField = WriteOptions.class.getDeclaredField("accessorFactories");
        } catch (NoSuchFieldException e) {
            // Fallback for newer versions where the field was renamed.
            mapField = WriteOptions.class.getDeclaredField("accessorFactoryMap");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories = (Map<String, AccessorFactory>) mapField.get(options);

        // Assert – the map contains the factory under the given name and the instance is the same mock
        assertNotNull("accessorFactories map should not be null", accessorFactories);
        assertTrue("accessorFactories should contain the added factory name",
                accessorFactories.containsKey(factoryName));
        assertSame("The stored AccessorFactory should be the same instance that was added",
                mockFactory, accessorFactories.get(factoryName));
    }
}
