package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and a mock AccessorFactory with a known name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        Mockito.when(mockFactory.getName()).thenReturn("testFactory");

        // The builder API provides addAccessorFactory; if not, use the accessorFactories setter.
        // This call adds the mock factory to the internal list.
        builder.addAccessorFactory(mockFactory);

        // Use reflection to obtain the internal list of factories for verification
        Field factoriesField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<AccessorFactory> factoriesBefore = (List<AccessorFactory>) factoriesField.get(builder);

        // Verify that the factory was added
        assertTrue("Factory should be present before removal", factoriesBefore.contains(mockFactory));

        // Act: remove the factory by its name
        builder.removeAccessorFactory("testFactory");

        // Retrieve the list again after removal
        @SuppressWarnings("unchecked")
        List<AccessorFactory> factoriesAfter = (List<AccessorFactory>) factoriesField.get(builder);

        // Assert: the factory is no longer present
        assertFalse("Factory should have been removed", factoriesAfter.contains(mockFactory));

        // Also verify that removing a non‑existent name does not affect the list
        int sizeAfter = factoriesAfter.size();
        builder.removeAccessorFactory("nonExistentFactory");
        @SuppressWarnings("unchecked")
        List<AccessorFactory> factoriesFinal = (List<AccessorFactory>) factoriesField.get(builder);
        assertEquals("List size should remain unchanged when removing unknown name", sizeAfter, factoriesFinal.size());
    }
}
