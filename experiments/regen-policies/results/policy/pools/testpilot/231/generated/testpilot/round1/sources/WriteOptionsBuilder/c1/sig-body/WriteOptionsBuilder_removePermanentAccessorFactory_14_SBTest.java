package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removePermanentAccessorFactory_14_SBTest {

    @Test
    public void testRemovePermanentAccessorFactory() throws Exception {
        // Obtain the private static map that holds the permanent accessor factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state for the test key
        factories.remove("testFactory");

        // Create a mock AccessorFactory and put it into the map under a known name
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        factories.put("testFactory", mockFactory);

        // Verify that the factory is present before removal
        assertTrue("Factory should be present before removal", factories.containsKey("testFactory"));
        assertSame("Stored factory should be the mock we added", mockFactory, factories.get("testFactory"));

        // Call the method under test
        WriteOptionsBuilder.removePermanentAccessorFactory("testFactory");

        // Verify that the factory has been removed
        assertFalse("Factory should have been removed", factories.containsKey("testFactory"));
    }
}
