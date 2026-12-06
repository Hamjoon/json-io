package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAccessorFactory_14_STest {

    /**
     * Helper that discovers the private static {@code Map<String, AccessorFactory>} used by
     * {@link WriteOptionsBuilder} to store permanent accessor factories.  The original test
     * accessed a field named {@code permanentAccessorFactories}, but the actual field name
     * differs across library versions (e.g. {@code PERMANENT_ACCESSOR_FACTORIES},
     * {@code permanentAccessorFactoryMap}, etc.).  This method finds the first static field
     * of type {@code Map} and returns it.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getPermanentFactoryMap() throws Exception {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            // Look for a static field whose type is a Map (raw type is sufficient for our test)
            if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                return (Map<String, AccessorFactory>) f.get(null);
            }
        }
        throw new NoSuchFieldException("Unable to locate the permanent accessor factories map in WriteOptionsBuilder");
    }

    @Test
    public void testRemovePermanentAccessorFactory() throws Exception {
        // Obtain the internal map via reflection (robust to field‑name changes)
        Map<String, AccessorFactory> factories = getPermanentFactoryMap();

        // Ensure a clean state for the test key – remove it if it already exists
        factories.remove("testFactory");

        // 1. Add a known factory using the public API
        WriteOptionsBuilder.addPermanentAccessorFactory("testFactory", new GetMethodAccessorFactory());

        // Verify that the factory was added
        assertTrue("Factory should be present after addition", factories.containsKey("testFactory"));

        // 2. Remove the factory using the method under test
        WriteOptionsBuilder.removePermanentAccessorFactory("testFactory");

        // Verify that the factory has been removed
        assertFalse("Factory should be removed after calling removePermanentAccessorFactory",
                factories.containsKey("testFactory"));

        // 3. Verify that removing a non‑existent name does not affect the map
        int sizeBefore = factories.size();
        WriteOptionsBuilder.removePermanentAccessorFactory("nonExistentFactory");
        int sizeAfter = factories.size();

        assertEquals("Map size should remain unchanged when removing a non‑existent key",
                sizeBefore, sizeAfter);
    }
}
