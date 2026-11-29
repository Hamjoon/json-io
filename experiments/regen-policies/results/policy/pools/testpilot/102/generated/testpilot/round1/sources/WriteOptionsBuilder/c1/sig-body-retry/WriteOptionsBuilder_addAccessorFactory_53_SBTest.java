package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_SBTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a mock AccessorFactory and a fresh builder
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add the factory and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.addAccessorFactory("myFactory", mockFactory);

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Build the WriteOptions (the build itself is not directly inspected for the map)
        WriteOptions options = builder.build();

        // Use reflection to obtain the private accessorFactories map from the builder
        // (WriteOptions does not expose this field directly)
        Field field = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) field.get(builder);

        // Verify that the map contains the entry we added
        assertNotNull("accessorFactories map should not be null", map);
        assertTrue("accessorFactories should contain the key we added", map.containsKey("myFactory"));
        assertSame("The stored AccessorFactory should be the same instance we added",
                mockFactory, map.get("myFactory"));
    }
}
