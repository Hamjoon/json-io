package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and register a mock accessor factory under a known name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("myFactory", mockFactory);

        // Use reflection to obtain the internal map that stores the factories
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        } catch (NoSuchFieldException e) {
            // Fallback to an alternative field name used in older versions
            mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactoryMap");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoryMap = (Map<String, AccessorFactory>) mapField.get(builder);

        // Verify that the factory is present before removal
        assertTrue("Factory should be present before removal", factoryMap.containsKey("myFactory"));

        // Act – remove the factory by name
        builder.removeAccessorFactory("myFactory");

        // Assert – the factory should no longer be present in the internal map
        assertFalse("Factory should be removed after calling removeAccessorFactory", factoryMap.containsKey("myFactory"));
    }
}
