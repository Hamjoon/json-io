package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentAccessorFactory(String, AccessorFactory)}.
 */
public class WriteOptionsBuilder_addPermanentAccessorFactory_12_SBTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange: create a mock AccessorFactory
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "testFactory";

        // Use reflection to obtain the private static BASE_ACCESSOR_FACTORIES map
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state: remove any previous entry with the same name
        AccessorFactory previous = baseMap.remove(factoryName);

        try {
            // Act: add the mock factory permanently
            WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

            // Assert: the map now contains the entry and the value is exactly the mock we added
            assertTrue("BASE_ACCESSOR_FACTORIES should contain the new factory name",
                    baseMap.containsKey(factoryName));
            assertSame("The stored factory should be the same instance that was added",
                    mockFactory, baseMap.get(factoryName));
        } finally {
            // Cleanup: restore original state to avoid side‑effects for other tests
            if (previous != null) {
                baseMap.put(factoryName, previous);
            } else {
                baseMap.remove(factoryName);
            }
        }
    }
}
