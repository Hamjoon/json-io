package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_55_SDTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange – create a fresh builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Act – add the factory and capture the returned builder
        WriteOptionsBuilder returned = builder.addAccessorFactory("myFactory", mockFactory);

        // Assert – the method must be fluent (return the same builder)
        assertSame("addAccessorFactory should return the same builder for chaining", builder, returned);

        // Build the WriteOptions instance – the factories are stored inside the built options,
        // not directly in the builder.
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal accessor‑factory map from WriteOptions.
        // The field name in the current library version is "accessorFactories".
        Field mapField = WriteOptions.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(options);

        // Verify the map was created and contains the entry we added.
        assertNotNull("The accessor‑factory map should have been initialised", factories);
        assertTrue("The map should contain the key we added", factories.containsKey("myFactory"));
        assertSame("The map should contain the exact factory instance we supplied",
                mockFactory, factories.get("myFactory"));
    }
}
