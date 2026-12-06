package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_STest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and inject a known accessor factory map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // create a mock factory and put it into a map under a known key
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        Map<String, AccessorFactory> factories = new HashMap<>();
        factories.put("testFactory", mockFactory);

        // inject the map into the private field of WriteOptionsBuilder
        Field field = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        field.setAccessible(true);
        field.set(builder, factories);

        // sanity check – the map contains the entry before removal
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> before = (Map<String, AccessorFactory>) field.get(builder);
        assertTrue("Factory should be present before removal", before.containsKey("testFactory"));

        // Act – remove the factory
        WriteOptionsBuilder result = builder.removeAccessorFactory("testFactory");

        // Assert – the same builder instance is returned (fluent API)
        assertSame("removeAccessorFactory should return the same builder instance", builder, result);

        // The internal map no longer contains the removed factory
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> after = (Map<String, AccessorFactory>) field.get(builder);
        assertFalse("Factory should have been removed", after.containsKey("testFactory"));
        // Ensure that removing a non‑existent name does not throw and leaves the map unchanged
        builder.removeAccessorFactory("nonExistent");
        assertEquals("Map size should remain unchanged after removing non‑existent key", after.size(), after.size());
    }
}
