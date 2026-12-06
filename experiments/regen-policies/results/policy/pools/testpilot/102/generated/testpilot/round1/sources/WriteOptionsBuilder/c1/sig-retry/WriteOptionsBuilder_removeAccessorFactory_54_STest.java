package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_STest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and register a mock factory under a known name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // The builder API provides addAccessorFactory; if it does not exist the test will fail,
        // which correctly signals that the API contract has changed.
        builder.addAccessorFactory(factoryName, mockFactory);

        // Use reflection to obtain the internal map that stores factories.
        // The exact field name may change between library versions, so we locate the first
        // Map‑typed field declared in WriteOptionsBuilder.
        Field factoriesField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                factoriesField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal factories map field in WriteOptionsBuilder", factoriesField);
        factoriesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesMap = (Map<String, AccessorFactory>) factoriesField.get(builder);

        // Verify that the factory was indeed added
        assertTrue("Factory should be present after addition", factoriesMap.containsKey(factoryName));
        assertSame("Stored factory should be the mock we added", mockFactory, factoriesMap.get(factoryName));

        // Act: remove the factory by name
        builder.removeAccessorFactory(factoryName);

        // Assert: the factory is no longer present in the internal map
        assertFalse("Factory should be removed after calling removeAccessorFactory", factoriesMap.containsKey(factoryName));
    }
}
