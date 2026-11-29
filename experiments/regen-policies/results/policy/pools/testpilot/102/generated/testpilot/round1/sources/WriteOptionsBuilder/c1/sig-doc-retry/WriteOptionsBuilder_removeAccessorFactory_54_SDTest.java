package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SDTest {

    /**
     * Helper that discovers the internal map that stores accessor factories.
     * The exact field name has changed across versions of json‑io, so we locate it
     * dynamically by looking for a {@code Map<String, AccessorFactory>} field whose
     * name contains the word “factory”.
     *
     * @param builder the builder instance to inspect
     * @return the map that holds the factories
     * @throws Exception if the map cannot be located
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getFactoryMap(WriteOptionsBuilder builder) throws Exception {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            // we are interested in a Map field that likely stores factories
            if (Map.class.isAssignableFrom(f.getType())
                && f.getName().toLowerCase().contains("factory")) {
                f.setAccessible(true);
                return (Map<String, AccessorFactory>) f.get(builder);
            }
        }
        throw new NoSuchFieldException("Unable to locate the accessor factory map in WriteOptionsBuilder");
    }

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and register a mock accessor factory under a known name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("myFactory", mockFactory);

        // Obtain the internal map that stores the factories (using the helper above)
        Map<String, AccessorFactory> factoryMap = getFactoryMap(builder);

        // Verify that the factory is present before removal
        assertTrue("Factory should be present before removal", factoryMap.containsKey("myFactory"));

        // Act – remove the factory by name
        builder.removeAccessorFactory("myFactory");

        // Assert – the factory should no longer be present in the internal map
        assertFalse("Factory should be removed after calling removeAccessorFactory",
                factoryMap.containsKey("myFactory"));
    }
}
