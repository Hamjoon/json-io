package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_56_SDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and register a mock accessor factory under a known name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "testFactory";

        // The public API provides addAccessorFactory; if it does not exist we fall back to reflection.
        try {
            builder.addAccessorFactory(factoryName, mockFactory);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection to inject the factory directly into the private map
            Field mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) mapField.get(builder);
            map.put(factoryName, mockFactory);
        }

        // Verify that the factory is present before removal
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> beforeMap = (Map<String, AccessorFactory>) mapField.get(builder);
        assertTrue("Factory should be registered before removal", beforeMap.containsKey(factoryName));

        // Act: remove the factory using the method under test
        WriteOptionsBuilder returned = builder.removeAccessorFactory(factoryName);

        // Assert: the same builder instance is returned (fluent API)
        assertSame("removeAccessorFactory should return the same builder instance", builder, returned);

        // Assert: the factory is no longer present in the internal map
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> afterMap = (Map<String, AccessorFactory>) mapField.get(builder);
        assertFalse("Factory should be removed after removeAccessorFactory call", afterMap.containsKey(factoryName));
    }
}
