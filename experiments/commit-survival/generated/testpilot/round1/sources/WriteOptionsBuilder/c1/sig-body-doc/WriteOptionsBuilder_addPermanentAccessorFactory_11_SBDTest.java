package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

public class WriteOptionsBuilder_addPermanentAccessorFactory_11_SBDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange – create a mock AccessorFactory
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Use reflection to obtain the private static BASE_ACCESSOR_FACTORIES map
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure the test key is not present before the call (clean state)
        baseMap.remove("testFactory");
        assertFalse("Map should not contain the key before addition", baseMap.containsKey("testFactory"));

        // Act – invoke the method under test
        WriteOptionsBuilder.addPermanentAccessorFactory("testFactory", mockFactory);

        // Assert – the map now contains the entry with the exact factory instance
        assertTrue("Map should contain the added key", baseMap.containsKey("testFactory"));
        assertSame("Map should contain the exact factory instance", mockFactory, baseMap.get("testFactory"));

        // Cleanup – remove the test entry to avoid side‑effects for other tests
        baseMap.remove("testFactory");
    }
}
