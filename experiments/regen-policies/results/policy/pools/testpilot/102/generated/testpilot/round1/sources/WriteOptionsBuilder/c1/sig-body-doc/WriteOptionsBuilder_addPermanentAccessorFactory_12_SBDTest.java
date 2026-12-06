package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_12_SBDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Obtain the private static map that holds the permanent factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state for the test
        baseMap.clear();

        // First factory
        AccessorFactory factory1 = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder.addPermanentAccessorFactory("myFactory", factory1);

        // Verify that the map now contains the entry
        assertEquals("Map should contain exactly one entry after first addition", 1, baseMap.size());
        assertTrue("Map should contain key 'myFactory'", baseMap.containsKey("myFactory"));
        assertSame("Stored factory should be the one we added", factory1, baseMap.get("myFactory"));

        // Second factory with the same name – should replace the previous one without changing size
        AccessorFactory factory2 = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder.addPermanentAccessorFactory("myFactory", factory2);

        assertEquals("Map size should remain 1 after replacing the factory with same name", 1, baseMap.size());
        assertSame("Stored factory should be the second one after replacement", factory2, baseMap.get("myFactory"));
    }
}
