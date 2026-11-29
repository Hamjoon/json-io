package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_13_STest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange – create a mock AccessorFactory
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // Act – register the factory as a permanent accessor factory
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // --------------------------------------------------------------------
        // The internal map that stores permanent factories is private static.
        // In different versions of json‑io the field name may be
        //   "permanentAccessorFactories"  (camel‑case) or
        //   "PERMANENT_ACCESSOR_FACTORIES" (all caps).
        // The test therefore looks for either name via reflection.
        // --------------------------------------------------------------------
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("permanentAccessorFactories");
        } catch (NoSuchFieldException e) {
            // fallback to the all‑caps constant name used in newer releases
            mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ACCESSOR_FACTORIES");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> permanentMap =
                (Map<String, AccessorFactory>) mapField.get(null);

        // Assert – the map contains the entry we just added and the stored value is the same instance.
        assertNotNull("Permanent accessor factories map should not be null", permanentMap);
        assertTrue("Map should contain the factory name we added", permanentMap.containsKey(factoryName));
        assertSame("Stored factory should be the same instance we passed in",
                mockFactory, permanentMap.get(factoryName));
    }
}
