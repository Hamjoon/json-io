package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_11_SBTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange: a unique name and a mock factory
        String uniqueName = "testFactory_" + System.nanoTime();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Use reflection to obtain the private static map that stores permanent factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseFactories = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure the map does not already contain the test entry
        assertFalse("Pre‑condition failed: map already contains the test key", baseFactories.containsKey(uniqueName));

        try {
            // Act: add the permanent accessor factory
            WriteOptionsBuilder.addPermanentAccessorFactory(uniqueName, mockFactory);

            // Assert: the map now contains the entry and the stored factory is the same instance we passed
            assertTrue("Factory should have been added to the map", baseFactories.containsKey(uniqueName));
            assertSame("Stored factory should be the same instance that was added", mockFactory, baseFactories.get(uniqueName));
        } finally {
            // Clean‑up: remove the test entry so it does not affect other tests
            baseFactories.remove(uniqueName);
        }
    }
}
