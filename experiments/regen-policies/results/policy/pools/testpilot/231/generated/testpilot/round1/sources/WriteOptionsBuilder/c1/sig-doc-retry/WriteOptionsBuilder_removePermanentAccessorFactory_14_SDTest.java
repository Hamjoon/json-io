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
        // -----------------------------------------------------------------
        // 1. Register a dummy AccessorFactory permanently under a unique name.
        // -----------------------------------------------------------------
        String factoryName = "unitTestFactory";
        AccessorFactory dummyFactory = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, dummyFactory);

        // -----------------------------------------------------------------
        // 2. Obtain the internal permanent factories map via reflection.
        //    The field in WriteOptionsBuilder is named PERMANENT_ACCESSOR_FACTORIES.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> permanentMap =
                (Map<String, AccessorFactory>) mapField.get(null);

        // -----------------------------------------------------------------
        // 3. Verify that the factory is present after registration.
        // -----------------------------------------------------------------
        assertTrue("Factory should be registered", permanentMap.containsKey(factoryName));
        assertSame("Registered factory should be the same instance",
                dummyFactory, permanentMap.get(factoryName));

        // -----------------------------------------------------------------
        // 4. Remove the factory using the method under test.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.removePermanentAccessorFactory(factoryName);

        // -----------------------------------------------------------------
        // 5. Verify that the factory has been removed.
        // -----------------------------------------------------------------
        assertFalse("Factory should have been removed", permanentMap.containsKey(factoryName));

        // -----------------------------------------------------------------
        // 6. Removing a non‑existent factory must not throw an exception.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.removePermanentAccessorFactory("nonExistentFactory");
        // No exception means the test passes.
    }
}
