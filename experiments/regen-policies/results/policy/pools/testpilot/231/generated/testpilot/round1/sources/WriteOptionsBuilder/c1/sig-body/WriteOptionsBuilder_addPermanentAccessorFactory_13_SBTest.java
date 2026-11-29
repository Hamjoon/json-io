package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_13_SBTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange – obtain the private static map that stores the factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseMap = (Map<String, AccessorFactory>) mapField.get(null);
        assertNotNull("BASE_ACCESSOR_FACTORIES map should exist", baseMap);

        // Ensure a clean state for the key we will use
        baseMap.remove("testFactory");

        // Act – add first factory
        AccessorFactory firstFactory = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder.addPermanentAccessorFactory("testFactory", firstFactory);

        // Assert – map contains the first factory
        assertTrue("Map should contain the key after first add", baseMap.containsKey("testFactory"));
        assertSame("Stored factory should be the first one added", firstFactory, baseMap.get("testFactory"));
        int sizeAfterFirstAdd = baseMap.size();

        // Act – add a second factory with the same name (should replace)
        AccessorFactory secondFactory = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder.addPermanentAccessorFactory("testFactory", secondFactory);

        // Assert – map still has the same size but the value is replaced
        assertEquals("Map size should not change when replacing an existing entry",
                sizeAfterFirstAdd, baseMap.size());
        assertSame("Stored factory should be the second one after replacement",
                secondFactory, baseMap.get("testFactory"));

        // Cleanup – remove the test entry to avoid side‑effects for other tests
        baseMap.remove("testFactory");
    }
}
