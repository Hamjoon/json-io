package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_12_SBTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange: create a mock AccessorFactory and a unique name
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "unitTestFactory_" + System.nanoTime();

        // Use reflection to obtain the private static map that stores the factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoryMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure the map does not already contain our test key
        assertFalse("Pre‑condition failed: map already contains the test key", factoryMap.containsKey(factoryName));
        int sizeBefore = factoryMap.size();

        // Act: add the permanent accessor factory
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // Assert: the map now contains the new entry and the size increased by one
        assertTrue("Factory map should contain the newly added key", factoryMap.containsKey(factoryName));
        assertEquals("Factory map should contain the exact factory instance that was added",
                mockFactory, factoryMap.get(factoryName));
        assertEquals("Factory map size should have increased by one", sizeBefore + 1, factoryMap.size());

        // Clean‑up: remove the test entry so it does not affect other tests
        factoryMap.remove(factoryName);
        assertFalse("Clean‑up failed: test key still present", factoryMap.containsKey(factoryName));
    }
}
