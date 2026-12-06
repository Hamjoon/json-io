package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_13_SBDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange: obtain the internal map that stores permanent accessor factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseFactories = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state for the test key
        final String testKey = "unitTestFactory";
        baseFactories.remove(testKey);

        // Verify the key is not present before the call
        assertFalse("Factory map should not contain the test key before addition", baseFactories.containsKey(testKey));

        // Create a mock AccessorFactory
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Act: add the mock factory permanently
        WriteOptionsBuilder.addPermanentAccessorFactory(testKey, mockFactory);

        // Assert: the map now contains the key and the exact factory instance
        assertTrue("Factory map should contain the test key after addition", baseFactories.containsKey(testKey));
        assertSame("Factory map should contain the exact factory instance that was added",
                mockFactory, baseFactories.get(testKey));

        // Clean‑up: remove the test entry so other tests are not affected
        baseFactories.remove(testKey);
        assertFalse("Factory map should be clean after test cleanup", baseFactories.containsKey(testKey));
    }
}
