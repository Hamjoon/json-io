package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // Use reflection to obtain the private static map that holds permanent factories.
        // The field name in json‑io is "permanentAccessorFactories".
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentAccessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> permanentMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Assert – the map contains the entry we just added and the stored value is the same instance.
        assertNotNull("Permanent accessor factories map should not be null", permanentMap);
        assertTrue("Map should contain the factory name we added", permanentMap.containsKey(factoryName));
        assertSame("Stored factory should be the same instance we passed in",
                mockFactory, permanentMap.get(factoryName));
    }
}
