package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_12_STest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange – create a mock AccessorFactory
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // Act – add the factory permanently
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // Use reflection to locate the private static map that stores permanent factories.
        // The exact field name may differ between library versions, so we locate it
        // by looking for a static Map field whose name contains "ACCESSOR".
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())
                    && f.getName().toUpperCase().contains("ACCESSOR")) {
                mapField = f;
                break;
            }
        }

        assertNotNull("Could not locate the permanent accessor factories map via reflection", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> permanentMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Assert – the map contains the entry we just added and the value is the mock we supplied.
        assertNotNull("Permanent accessor factories map should not be null", permanentMap);
        assertTrue("Map should contain the newly added factory name",
                permanentMap.containsKey(factoryName));
        assertSame("Factory instance stored in the map should be the same as the one supplied",
                mockFactory, permanentMap.get(factoryName));

        // Clean‑up – remove the test entry so it does not affect other tests.
        permanentMap.remove(factoryName);
    }
}
