package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAccessorFactory_14_STest {

    /**
     * Helper that discovers the private static map that holds the permanent accessor factories.
     * The exact field name may differ between library versions, so we locate it by type
     * (Map) and by the fact that it is static.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getPermanentAccessorFactoryMap() throws Exception {
        Field target = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            // we are looking for a static field of type Map
            if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                target = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent accessor factories map in WriteOptionsBuilder", target);
        target.setAccessible(true);
        return (Map<String, AccessorFactory>) target.get(null);
    }

    @Test
    public void testRemovePermanentAccessorFactory() throws Exception {
        // Obtain the (private static) map that holds permanent accessor factories
        Map<String, AccessorFactory> factories = getPermanentAccessorFactoryMap();

        // Ensure a clean state for the test – remove any leftover entry with the same key
        factories.remove("dummyFactory");

        // Create a mock AccessorFactory and register it under a known name
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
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
