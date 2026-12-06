package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAccessorFactory_14_SDTest {

    @Test
    public void testRemovePermanentAccessorFactory() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a unique name for the test factory
        final String factoryName = "unitTestFactory";

        // make sure the test starts with a clean slate (in case a previous test left it registered)
        WriteOptionsBuilder.removePermanentAccessorFactory(factoryName);

        // create a mock AccessorFactory and register it permanently
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // obtain the internal permanent‑factory map via reflection
        Map<String, AccessorFactory> permanentMap = getPermanentFactoryMap();

        // verify that the factory is indeed registered
        assertTrue("Factory should be present after registration", permanentMap.containsKey(factoryName));

        // ----- act -----------------------------------------------------------
        // remove the factory using the method under test
        WriteOptionsBuilder.removePermanentAccessorFactory(factoryName);

        // ----- assert --------------------------------------------------------
        // the factory should no longer be present
        assertFalse("Factory should be removed after calling removePermanentAccessorFactory",
                permanentMap.containsKey(factoryName));

        // removing a non‑existent name must be a no‑op and must not throw
        WriteOptionsBuilder.removePermanentAccessorFactory("nonExistentFactory");
    }

    /**
     * Uses reflection to obtain the private static map that holds the permanent
     * accessor factories inside {@link WriteOptionsBuilder}. The field name is
     * implementation‑specific; we try the known names used in json‑io versions.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getPermanentFactoryMap() throws Exception {
        // First try the constant name used in recent json‑io releases
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ACCESSOR_FACTORIES");
            f.setAccessible(true);
            return (Map<String, AccessorFactory>) f.get(null);
        } catch (NoSuchFieldException ignored) {
            // Fall back to the older field name
            Field f = WriteOptionsBuilder.class.getDeclaredField("permanentAccessorFactories");
            f.setAccessible(true);
            return (Map<String, AccessorFactory>) f.get(null);
        }
    }
}
