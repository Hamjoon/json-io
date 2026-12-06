package com.cedarsoftware.io;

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
        assertNotNull("The factories map should not be null", factories);

        // Use a unique key for the test to avoid interfering with any existing factories
        final String testKey = "testFactoryForRemoval";

        // Ensure the test key is not already present (clean state)
        factories.remove(testKey);

        // Insert a dummy entry (value can be null – we only care about the key)
        factories.put(testKey, null);
        assertTrue("Pre‑condition: test factory should be registered", factories.containsKey(testKey));

        try {
            // Remove the factory using the method under test
            WriteOptionsBuilder.removePermanentAccessorFactory(testKey);

            // Verify that the factory has been removed
            assertFalse("Factory '" + testKey + "' should have been removed", factories.containsKey(testKey));

            // Removing a non‑existent name should be a no‑op and not throw an exception
            WriteOptionsBuilder.removePermanentAccessorFactory("nonExistentFactory");
            // No exception means the test passes; also ensure the map state is unchanged for existing keys
            assertFalse("Non‑existent factory removal should not add anything",
                    factories.containsKey("nonExistentFactory"));
        } finally {
            // Clean‑up: make sure the test key is not left behind in case of unexpected failure
            factories.remove(testKey);
        }
    }
}
