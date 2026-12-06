package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_56_SBDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and add a dummy accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory dummyFactory = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("dummyFactory", dummyFactory);

        // Use reflection to obtain the internal map of accessor factories
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories = (Map<String, AccessorFactory>) mapField.get(options);

        // Verify that the factory was added
        assertTrue("Factory should be present before removal", accessorFactories.containsKey("dummyFactory"));

        // Act: remove the factory
        builder.removeAccessorFactory("dummyFactory");

        // Assert: the factory is no longer present
        assertFalse("Factory should be removed", accessorFactories.containsKey("dummyFactory"));

        // Additional check: removing a non‑existent factory does not throw and leaves map unchanged
        int sizeBefore = accessorFactories.size();
        builder.removeAccessorFactory("nonExistentFactory");
        assertEquals("Map size should remain unchanged when removing unknown key", sizeBefore, accessorFactories.size());
    }
}
