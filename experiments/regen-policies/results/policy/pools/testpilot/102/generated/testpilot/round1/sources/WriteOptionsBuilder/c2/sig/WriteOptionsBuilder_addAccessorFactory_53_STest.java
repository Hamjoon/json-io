package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_STest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myFactory";

        // Act
        WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, mockFactory);

        // Assert fluent API
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores accessor factories.
        // The field name in the current library version is "accessorFactories".
        // If the implementation changes, we fall back to any Map<String, AccessorFactory> field.
        Field mapField = null;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        } catch (NoSuchFieldException ignored) {
            // Look for any Map field that could hold the factories
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    mapField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the accessor factories map field via reflection", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(builder);

        // Verify that the factory was stored correctly
        assertTrue("Factory map should contain the added factory name", factories.containsKey(factoryName));
        assertSame("Factory map should contain the exact factory instance that was added",
                mockFactory, factories.get(factoryName));
    }
}
