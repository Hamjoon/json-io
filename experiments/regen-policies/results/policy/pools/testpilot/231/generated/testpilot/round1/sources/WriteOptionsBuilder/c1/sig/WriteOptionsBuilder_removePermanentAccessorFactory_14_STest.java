package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAccessorFactory_14_STest {

    @Test
    public void testRemovePermanentAccessorFactory() throws Exception {
        // Obtain the private static map that holds the permanent accessor factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentAccessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state for the test key
        factories.remove("testFactory");

        // 1. Add a known factory using the public API (if available) or directly via the map
        WriteOptionsBuilder.addPermanentAccessorFactory("testFactory", new GetMethodAccessorFactory());

        // Verify that the factory was added
        assertTrue("Factory should be present after addition", factories.containsKey("testFactory"));

        // 2. Remove the factory using the method under test
        WriteOptionsBuilder.removePermanentAccessorFactory("testFactory");

        // Verify that the factory has been removed
        assertFalse("Factory should be removed after calling removePermanentAccessorFactory",
                factories.containsKey("testFactory"));

        // 3. Verify that removing a non‑existent name does not affect the map
        int sizeBefore = factories.size();
        WriteOptionsBuilder.removePermanentAccessorFactory("nonExistentFactory");
        int sizeAfter = factories.size();

        assertEquals("Map size should remain unchanged when removing a non‑existent key",
                sizeBefore, sizeAfter);
    }
}
