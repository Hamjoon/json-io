package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_13_STest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Unique name for this test
        final String factoryName = "unitTestFactory";

        // Obtain the private static map that holds permanent factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> permanentMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state before the test runs
        AccessorFactory previous = permanentMap.remove(factoryName);

        try {
            // Verify the map does not contain the test key initially
            assertThat(permanentMap.containsKey(factoryName), is(false));

            // Create a mock AccessorFactory
            AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

            // Call the method under test
            WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

            // The map should now contain the entry with the exact mock instance
            assertThat(permanentMap, hasKey(factoryName));
            assertThat(permanentMap.get(factoryName), sameInstance(mockFactory));

            // Adding another factory with the same name should replace the previous one
            AccessorFactory secondMock = Mockito.mock(AccessorFactory.class);
            WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, secondMock);
            assertThat(permanentMap.get(factoryName), sameInstance(secondMock));
        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (previous != null) {
                permanentMap.put(factoryName, previous);
            } else {
                permanentMap.remove(factoryName);
            }
        }
    }
}
