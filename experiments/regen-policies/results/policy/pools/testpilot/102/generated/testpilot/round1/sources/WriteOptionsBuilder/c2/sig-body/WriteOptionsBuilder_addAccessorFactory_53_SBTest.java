package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_SBTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = org.mockito.Mockito.mock(AccessorFactory.class);
        String factoryName = "myFactory";

        // Act: add the factory and capture the returned builder
        WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, mockFactory);

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Use reflection to reach the private WriteOptions field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Inside WriteOptions, the map is called accessorFactories
        Field mapField = writeOptions.getClass().getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories = (Map<String, AccessorFactory>) mapField.get(writeOptions);

        // Assert 2: the map contains the factory under the given name
        assertTrue("accessorFactories map should contain the added factory name", accessorFactories.containsKey(factoryName));
        assertSame("The stored factory should be the same instance that was added", mockFactory, accessorFactories.get(factoryName));
    }
}
