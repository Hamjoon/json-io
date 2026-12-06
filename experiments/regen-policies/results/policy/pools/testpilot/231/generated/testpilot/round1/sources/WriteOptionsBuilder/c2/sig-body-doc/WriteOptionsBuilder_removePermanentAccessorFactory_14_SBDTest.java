package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#removePermanentAccessorFactory(String)}.
 */
public class WriteOptionsBuilder_removePermanentAccessorFactory_14_SBDTest {

    @Test
    public void testRemovePermanentAccessorFactory() throws Exception {
        // Use reflection to obtain the private static map that holds permanent factories.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseFactories = (Map<String, AccessorFactory>) mapField.get(null);

        // Choose a unique key for the test to avoid colliding with existing factories.
        String testKey = "TEST_FACTORY_" + System.nanoTime();

        // Ensure the key is not already present.
        assertFalse("Pre‑condition failed: test key already present", baseFactories.containsKey(testKey));

        // Insert a mock AccessorFactory under the test key.
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        baseFactories.put(testKey, mockFactory);

        // Verify that the factory is now registered.
        assertTrue("Factory should be registered before removal", baseFactories.containsKey(testKey));

        // Call the method under test.
        WriteOptionsBuilder.removePermanentAccessorFactory(testKey);

        // Verify that the factory has been removed.
        assertFalse("Factory should be removed after calling removePermanentAccessorFactory", baseFactories.containsKey(testKey));

        // Clean‑up: if for any reason the test failed and left the entry behind, remove it.
        baseFactories.remove(testKey);
    }
}
