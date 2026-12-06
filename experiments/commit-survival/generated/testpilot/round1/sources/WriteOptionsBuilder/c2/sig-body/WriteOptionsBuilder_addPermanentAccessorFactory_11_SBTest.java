package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_11_SBTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Obtain the private static map that stores the permanent factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state for the test
        baseMap.clear();

        // Create a mock AccessorFactory
        AccessorFactory mockFactory1 = Mockito.mock(AccessorFactory.class);
        AccessorFactory mockFactory2 = Mockito.mock(AccessorFactory.class);

        // Add the first factory
        WriteOptionsBuilder.addPermanentAccessorFactory("myFactory", mockFactory1);

        // Verify that the map now contains the entry
        assertTrue("Map should contain the key after first addition", baseMap.containsKey("myFactory"));
        assertSame("Stored factory should be the one that was added first", mockFactory1, baseMap.get("myFactory"));

        // Add a second factory with the same name – it should replace the previous one
        WriteOptionsBuilder.addPermanentAccessorFactory("myFactory", mockFactory2);

        // Verify replacement
        assertTrue("Map should still contain the key after replacement", baseMap.containsKey("myFactory"));
        assertSame("Stored factory should be the second one after replacement", mockFactory2, baseMap.get("myFactory"));

        // Clean up after test
        baseMap.clear();
    }
}
