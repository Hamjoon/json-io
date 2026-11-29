package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAccessorFactory_14_SBDTest {

    @Test
    public void testRemovePermanentAccessorFactory() throws Exception {
        // Obtain the private static map that holds the permanent accessor factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(null);

        // The library registers a "getMethod" factory by default; verify it is present
        assertTrue("Pre‑condition: 'getMethod' factory should be registered", factories.containsKey("getMethod"));

        // Remove the factory using the method under test
        WriteOptionsBuilder.removePermanentAccessorFactory("getMethod");

        // Verify that the factory has been removed
        assertFalse("Factory 'getMethod' should have been removed", factories.containsKey("getMethod"));

        // Removing a non‑existent name should be a no‑op and not throw an exception
        WriteOptionsBuilder.removePermanentAccessorFactory("nonExistentFactory");
        // No exception means the test passes; also ensure the map state is unchanged for existing keys
        assertFalse("Non‑existent factory removal should not add anything", factories.containsKey("nonExistentFactory"));
    }
}
