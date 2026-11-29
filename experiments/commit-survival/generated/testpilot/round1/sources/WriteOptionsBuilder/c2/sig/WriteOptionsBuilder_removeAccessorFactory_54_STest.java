package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_STest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and register a mock accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("myFactory", mockFactory);

        // Use reflection to obtain the internal map of factories
        Field factoriesField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(builder);

        // Verify the factory was added
        assertTrue("Factory should be present before removal", factories.containsKey("myFactory"));

        // Act: remove the factory
        WriteOptionsBuilder returned = builder.removeAccessorFactory("myFactory");

        // Assert: method returns the same builder (fluent API)
        assertSame("removeAccessorFactory should return the same builder instance", builder, returned);

        // Verify the factory is no longer present
        factories = (Map<String, AccessorFactory>) factoriesField.get(builder);
        assertFalse("Factory should be removed", factories.containsKey("myFactory"));

        // Act & Assert: removing a non‑existent factory does not throw and leaves map unchanged
        int sizeBefore = factories.size();
        builder.removeAccessorFactory("nonExistentFactory");
        factories = (Map<String, AccessorFactory>) factoriesField.get(builder);
        assertEquals("Map size should remain unchanged when removing a non‑existent factory", sizeBefore, factories.size());
    }
}
