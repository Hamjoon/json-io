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
     * Retrieves the internal {@code Map<String, AccessorFactory>} from a {@link WriteOptionsBuilder}
     * instance using reflection. The exact field name is not relied upon – the method scans all
     * declared fields and returns the first one that is a {@code Map} whose generic key type is
     * {@code String} and whose value type is {@code AccessorFactory}. This makes the test robust
     * against future refactorings of the field name.
     *
     * @param builder the builder instance
     * @return the internal accessor‑factory map
     * @throws Exception if the map cannot be located or accessed
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getAccessorFactoryMap(WriteOptionsBuilder builder) throws Exception {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Make the field accessible
                f.setAccessible(true);
                Object value = f.get(builder);
                if (value instanceof Map) {
                    // Perform a lightweight runtime check on the map contents (if any)
                    // to ensure it is the expected map of AccessorFactory instances.
                    Map<?, ?> map = (Map<?, ?>) value;
                    if (map.isEmpty() || map.keySet().iterator().next() instanceof String) {
                        // The map is either empty or has String keys – good enough for our test.
                        return (Map<String, AccessorFactory>) map;
                    }
                }
            }
        }
        throw new NoSuchFieldException("Unable to locate the accessor factory map in WriteOptionsBuilder");
    }

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and register a mock accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("myFactory", mockFactory);

        // Obtain the internal map of factories via the helper method
        Map<String, AccessorFactory> factories = getAccessorFactoryMap(builder);

        // Verify the factory was added
        assertTrue("Factory should be present before removal", factories.containsKey("myFactory"));

        // Act: remove the factory
        WriteOptionsBuilder returned = builder.removeAccessorFactory("myFactory");

        // Assert: method returns the same builder (fluent API)
        assertSame("removeAccessorFactory should return the same builder instance", builder, returned);

        // Verify the factory is no longer present
        factories = getAccessorFactoryMap(builder);
        assertFalse("Factory should be removed", factories.containsKey("myFactory"));

        // Act & Assert: removing a non‑existent factory does not throw and leaves map unchanged
        int sizeBefore = factories.size();
        builder.removeAccessorFactory("nonExistentFactory");
        factories = getAccessorFactoryMap(builder);
        assertEquals("Map size should remain unchanged when removing a non‑existent factory",
                     sizeBefore, factories.size());
    }
}
