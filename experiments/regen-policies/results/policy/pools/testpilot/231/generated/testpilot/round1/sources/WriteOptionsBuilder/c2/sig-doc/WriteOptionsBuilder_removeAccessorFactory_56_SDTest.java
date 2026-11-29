package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_56_SDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Prepare a map that mimics the internal accessor‑factory registry
        Map<String, AccessorFactory> factories = new HashMap<>();
        factories.put("myFactory", new GetMethodAccessorFactory());

        // Inject the map into the private field of WriteOptionsBuilder
        Field field = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        field.setAccessible(true);
        field.set(builder, factories);

        // Verify the factory is present before removal
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> before = (Map<String, AccessorFactory>) field.get(builder);
        assertTrue("Factory should be present before removal", before.containsKey("myFactory"));

        // Call the method under test
        WriteOptionsBuilder returned = builder.removeAccessorFactory("myFactory");

        // The method should return the same builder instance (fluent API)
        assertSame("removeAccessorFactory should return the same builder", builder, returned);

        // Verify the factory has been removed
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> after = (Map<String, AccessorFactory>) field.get(builder);
        assertFalse("Factory should be removed after calling removeAccessorFactory", after.containsKey("myFactory"));
        assertEquals("Factory map should be empty after removal", 0, after.size());
    }
}
