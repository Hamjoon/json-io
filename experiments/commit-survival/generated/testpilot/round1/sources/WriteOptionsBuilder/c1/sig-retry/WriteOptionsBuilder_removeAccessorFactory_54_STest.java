package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_STest {

    /**
     * Finds the private {@code Map<String, AccessorFactory>} field inside {@link WriteOptionsBuilder}
     * that stores the accessor factories. The exact field name may vary between library versions,
     * so we locate it by type and a name hint.
     */
    private static Field findAccessorFactoriesField() throws NoSuchFieldException {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && f.getName().toLowerCase().contains("accessor")) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("Unable to locate accessor factories map field in WriteOptionsBuilder");
    }

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and add a known accessor factory via the public API
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("testFactory", mockFactory);

        // Locate the internal map that holds the factories
        Field factoriesField = findAccessorFactoriesField();

        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> beforeMap = (Map<String, AccessorFactory>) factoriesField.get(builder);
        assertTrue("Factory should be present before removal", beforeMap.containsKey("testFactory"));

        // Act – remove the factory
        WriteOptionsBuilder result = builder.removeAccessorFactory("testFactory");

        // Assert – the same builder instance is returned (fluent API)
        assertSame("removeAccessorFactory should return the same builder instance", builder, result);

        // The internal map no longer contains the removed factory
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> afterMap = (Map<String, AccessorFactory>) factoriesField.get(builder);
        assertFalse("Factory should have been removed", afterMap.containsKey("testFactory"));

        // Ensure that removing a non‑existent name does not throw and leaves the map unchanged
        int sizeAfterRemoval = afterMap.size();
        builder.removeAccessorFactory("nonExistent");
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> finalMap = (Map<String, AccessorFactory>) factoriesField.get(builder);
        assertEquals("Map size should remain unchanged after removing non‑existent key",
                sizeAfterRemoval, finalMap.size());
    }
}
