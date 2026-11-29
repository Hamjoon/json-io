package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_55_SBDTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange – create a builder and a mock accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Act – add the factory under a custom name
        builder.addAccessorFactory("customFactory", mockFactory);
        WriteOptions options = builder.build();

        // Use reflection to obtain the private accessor‑factory map from WriteOptions.
        // The field name has changed in recent versions of json‑io, so we try the
        // two possible names that have been used historically.
        Field mapField;
        try {
            mapField = WriteOptions.class.getDeclaredField("accessorFactories");
        } catch (NoSuchFieldException e) {
            // Fallback for older/newer versions where the field is called accessorFactoryMap
            mapField = WriteOptions.class.getDeclaredField("accessorFactoryMap");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories =
                (Map<String, AccessorFactory>) mapField.get(options);

        // Assert – the map contains the newly added entry
        assertNotNull("accessorFactories map should not be null", accessorFactories);
        assertTrue("Map should contain the custom key", accessorFactories.containsKey("customFactory"));
        assertEquals("The stored factory must be the one we added",
                mockFactory, accessorFactories.get("customFactory"));

        // Assert – the newly added factory appears first (LinkedHashMap preserves insertion order)
        Iterator<String> keyIter = accessorFactories.keySet().iterator();
        assertTrue("Map should have at least one entry", keyIter.hasNext());
        assertEquals("The first key must be the newly added factory name",
                "customFactory", keyIter.next());
    }
}
