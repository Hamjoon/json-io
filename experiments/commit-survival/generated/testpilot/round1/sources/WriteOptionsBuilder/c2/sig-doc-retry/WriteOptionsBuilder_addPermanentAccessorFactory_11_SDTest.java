package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.After;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_11_SDTest {

    /** Holds a reference to the internal permanent‑accessor‑factory map so we can clean it up after the test. */
    private static Map<String, AccessorFactory> permanentMap;

    /**
     * Finds the private static {@code Map<String, AccessorFactory>} that WriteOptionsBuilder uses to store
     * permanent accessor factories.  The field name in the library is {@code PERMANENT_ACCESSOR_FACTORIES},
     * but we also tolerate a name that contains the word “permanent” in case the implementation changes.
     *
     * @return the map field (made accessible) or {@code null} if it cannot be located.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> locatePermanentMap() throws Exception {
        // First try the exact field name that the library uses today.
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ACCESSOR_FACTORIES");
            if (Map.class.isAssignableFrom(f.getType()) && Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                return (Map<String, AccessorFactory>) f.get(null);
            }
        } catch (NoSuchFieldException ignored) {
            // fall‑through to a more tolerant search
        }

        // Fallback: look for any static Map field whose name contains “permanent”.
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && Modifier.isStatic(f.getModifiers())
                    && f.getName().toLowerCase().contains("permanent")) {
                f.setAccessible(true);
                return (Map<String, AccessorFactory>) f.get(null);
            }
        }
        return null;
    }

    @After
    public void cleanUp() {
        // Ensure the test does not leave a permanent entry that could affect other tests.
        if (permanentMap != null) {
            permanentMap.remove("myTestFactory");
        }
    }

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange – create a mock AccessorFactory and a unique name
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // Act – register the factory permanently
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // Locate the internal static map that holds permanent accessor factories.
        permanentMap = locatePermanentMap();
        assertNotNull("Unable to locate the internal permanent accessor factories map", permanentMap);

        // Assert – the map contains the newly added factory under the correct name
        assertTrue("Map should contain the added factory name", permanentMap.containsKey(factoryName));
        assertSame("Stored factory instance should be the same as the one added",
                mockFactory, permanentMap.get(factoryName));
    }
}
