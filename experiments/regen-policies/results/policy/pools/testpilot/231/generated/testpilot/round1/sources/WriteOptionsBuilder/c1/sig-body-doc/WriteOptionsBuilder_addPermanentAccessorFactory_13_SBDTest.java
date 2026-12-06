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
        // Arrange: create a mock AccessorFactory
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "unitTestFactory";

        // Use reflection to obtain the private static map that stores permanent factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseFactories = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state for the test key (remove if present from previous runs)
        baseFactories.remove(factoryName);

        // Act: add the mock factory permanently
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // Assert: the map now contains the entry with the exact instance we added
        assertTrue("BASE_ACCESSOR_FACTORIES should contain the new factory name",
                baseFactories.containsKey(factoryName));
        assertSame("The stored factory should be the same instance that was added",
                mockFactory, baseFactories.get(factoryName));
    }
}
