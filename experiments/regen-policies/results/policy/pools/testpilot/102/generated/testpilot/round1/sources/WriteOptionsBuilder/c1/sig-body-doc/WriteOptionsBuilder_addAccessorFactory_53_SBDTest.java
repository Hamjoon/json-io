package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_SBDTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a builder and a sample accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory factory = new GetMethodAccessorFactory();

        // Act: add the factory and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.addAccessorFactory("myFactory", factory);

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside WriteOptions, the map of factories is stored in a private field named 'accessorFactories'
        Field mapField = options.getClass().getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories = (Map<String, AccessorFactory>) mapField.get(options);

        // Verify that the map now contains the entry we added
        assertTrue("accessorFactories should contain the added key", accessorFactories.containsKey("myFactory"));
        assertSame("The stored factory should be the same instance that was added",
                factory, accessorFactories.get("myFactory"));
    }
}
