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

        // Assert – the internal accessor‑factory map must contain the entry we added.
        // The field name used by WriteOptionsBuilder is "accessorFactories".
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(builder);

        assertNotNull("The accessor‑factory map should have been initialised", factories);
        assertTrue("The map should contain the key we added", factories.containsKey("myFactory"));
        assertSame("The map should contain the exact factory instance we supplied",
                mockFactory, factories.get("myFactory"));
    }
}
