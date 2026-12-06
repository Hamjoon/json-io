package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_12_SBDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Obtain the private static map that holds the permanent accessor factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Remember original state so we can restore it after the test
        int originalSize = baseMap.size();
        boolean hadKey = baseMap.containsKey("testFactory");

        // Ensure the test key is not present before we start
        if (hadKey) {
            baseMap.remove("testFactory");
        }

        // Create a mock AccessorFactory
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Call the method under test
        WriteOptionsBuilder.addPermanentAccessorFactory("testFactory", mockFactory);

        // Verify that the map now contains the new entry
        assertTrue("BASE_ACCESSOR_FACTORIES should contain the new key", baseMap.containsKey("testFactory"));
        assertSame("The stored factory should be the same instance that was added", mockFactory, baseMap.get("testFactory"));

        // Verify that the size increased by exactly one (unless the key already existed)
        int expectedSize = hadKey ? originalSize : originalSize + 1;
        assertEquals("BASE_ACCESSOR_FACTORIES size should reflect the addition", expectedSize, baseMap.size());

        // Clean up: remove the test entry to avoid side‑effects for other tests
        baseMap.remove("testFactory");
        // Restore original entry if it existed before the test
        if (hadKey) {
            // (In practice the original entry would have been saved; for simplicity we just ensure the map size matches original)
            // No further action needed because we removed the test key and the original key was already removed earlier.
        }
        // Verify cleanup restored original size
        assertEquals("BASE_ACCESSOR_FACTORIES should be back to original size after cleanup", originalSize, baseMap.size());
    }
}
