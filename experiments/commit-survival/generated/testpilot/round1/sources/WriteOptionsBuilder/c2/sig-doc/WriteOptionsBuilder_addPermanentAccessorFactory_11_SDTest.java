package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_11_SDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange – create a mock AccessorFactory and a unique name
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // Act – register the factory permanently
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // Locate the internal static map that holds permanent accessor factories.
        // The exact field name is not part of the public API, so we locate it by type.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && Modifier.isStatic(f.getModifiers())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal permanent accessor factories map", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> permanentMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Assert – the map contains the newly added factory under the correct name
        assertNotNull("Permanent accessor factories map should not be null", permanentMap);
        assertTrue("Map should contain the added factory name", permanentMap.containsKey(factoryName));
        assertSame("Stored factory instance should be the same as the one added",
                mockFactory, permanentMap.get(factoryName));
    }
}
