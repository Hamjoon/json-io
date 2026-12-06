package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        // The builder requires the name to be supplied explicitly
        builder.addAccessorFactory("testFactory", mockFactory);

        // Use reflection to obtain the internal map of factories for verification
        Field factoriesField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesBefore = (Map<String, AccessorFactory>) factoriesField.get(builder);

        // Verify that the factory was added
        assertTrue("Factory should be present before removal", factoriesBefore.containsKey("testFactory"));
        assertSame("Map should contain the mock instance", mockFactory, factoriesBefore.get("testFactory"));

        // Act: remove the factory by its name
        builder.removeAccessorFactory("testFactory");

        // Retrieve the map again after removal
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesAfter = (Map<String, AccessorFactory>) factoriesField.get(builder);

        // Assert: the factory is no longer present
        assertFalse("Factory should have been removed", factoriesAfter.containsKey("testFactory"));
        assertFalse("Factory instance should not be present", factoriesAfter.containsValue(mockFactory));

        // Also verify that removing a non‑existent name does not affect the map
        int sizeAfter = factoriesAfter.size();
        builder.removeAccessorFactory("nonExistentFactory");
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesFinal = (Map<String, AccessorFactory>) factoriesField.get(builder);
        assertEquals("Map size should remain unchanged when removing unknown name",
                     sizeAfter, factoriesFinal.size());
    }
}
