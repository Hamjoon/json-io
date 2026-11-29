package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_56_SDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use the public API to register a factory – this is the intended way
        builder.addAccessorFactory("myFactory", new GetMethodAccessorFactory());

        // -----------------------------------------------------------------
        // The internal map that holds the factories lives inside the
        // WriteOptions instance that the builder delegates to.  We reach it
        // via reflection so we can assert on its contents without relying on
        // any additional public getters (which do not exist).
        // -----------------------------------------------------------------
        // 1. Get the WriteOptions object held by the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // 2. Get the map that stores the accessor factories
        Field factoriesField = writeOptions.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesBefore =
                (Map<String, AccessorFactory>) factoriesField.get(writeOptions);

        // Verify the factory is present before removal
        assertTrue("Factory should be present before removal", factoriesBefore.containsKey("myFactory"));
        assertEquals("Only one factory should be registered", 1, factoriesBefore.size());

        // Call the method under test
        WriteOptionsBuilder returned = builder.removeAccessorFactory("myFactory");

        // The method should return the same builder instance (fluent API)
        assertSame("removeAccessorFactory should return the same builder", builder, returned);

        // Verify the factory has been removed
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesAfter =
                (Map<String, AccessorFactory>) factoriesField.get(writeOptions);
        assertFalse("Factory should be removed after calling removeAccessorFactory", factoriesAfter.containsKey("myFactory"));
        assertEquals("Factory map should be empty after removal", 0, factoriesAfter.size());
    }
}
