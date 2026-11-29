package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_13_STest {

    /**
     * Retrieves the private static map that stores permanent accessor factories.
     * The actual field name may differ between library versions, so we locate it
     * dynamically by looking for a static field of type {@code Map} whose name
     * contains the words "PERMANENT" and "ACCESSOR".
     *
     * @return the map instance (never {@code null})
     * @throws Exception if the map cannot be located
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getPermanentAccessorFactoryMap() throws Exception {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())
                    && f.getName().toUpperCase().contains("PERMANENT")
                    && f.getName().toUpperCase().contains("ACCESSOR")) {
                f.setAccessible(true);
                return (Map<String, AccessorFactory>) f.get(null);
            }
        }
        throw new NoSuchFieldException("Unable to locate the permanent accessor factory map in WriteOptionsBuilder");
    }

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        final String factoryName = "unitTestFactory";

        // Obtain the (possibly differently‑named) static map via reflection
        Map<String, AccessorFactory> permanentMap = getPermanentAccessorFactoryMap();

        // Preserve any existing entry so we can restore it later
        AccessorFactory previous = permanentMap.remove(factoryName);

        try {
            // The map must not contain our test key at the start
            assertThat(permanentMap.containsKey(factoryName), is(false));

            // First mock factory
            AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
            WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

            // Verify the entry was added correctly
            assertThat(permanentMap, hasKey(factoryName));
            assertThat(permanentMap.get(factoryName), sameInstance(mockFactory));

            // Second mock factory – should replace the first one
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
