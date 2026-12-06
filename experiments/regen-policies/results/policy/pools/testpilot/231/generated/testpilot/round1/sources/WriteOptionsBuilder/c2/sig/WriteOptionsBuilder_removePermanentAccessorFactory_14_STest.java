package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAccessorFactory_14_STest {

    @Test
    public void testRemovePermanentAccessorFactory() throws Exception {
        // Obtain the private static map that holds permanent accessor factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state for the test
        factories.remove("dummyFactory");

        // Create a mock AccessorFactory and register it under a known name
        AccessorFactory mockFactory = org.mockito.Mockito.mock(AccessorFactory.class);
        factories.put("dummyFactory", mockFactory);

        // Verify that the factory is present before removal
        assertTrue("Factory should be present before removal", factories.containsKey("dummyFactory"));
        int sizeBefore = factories.size();

        // Call the method under test
        WriteOptionsBuilder.removePermanentAccessorFactory("dummyFactory");

        // Verify that the factory has been removed
        assertFalse("Factory should be removed", factories.containsKey("dummyFactory"));
        assertEquals("Map size should decrease by one after removal", sizeBefore - 1, factories.size());

        // Removing a non‑existent factory should not throw and leave the map unchanged
        int sizeAfter = factories.size();
        WriteOptionsBuilder.removePermanentAccessorFactory("nonExistentFactory");
        assertEquals("Map size should remain unchanged when removing a non‑existent key", sizeAfter, factories.size());
    }
}
