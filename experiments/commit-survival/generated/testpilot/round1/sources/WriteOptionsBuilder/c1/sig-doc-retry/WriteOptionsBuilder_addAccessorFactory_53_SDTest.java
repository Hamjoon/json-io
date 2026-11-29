package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_SDTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange – create a fresh builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Act – add the mock factory under a unique name
        builder.addAccessorFactory("mockFactory", mockFactory);

        // Build the WriteOptions instance – the factories are stored inside the built object,
        // not directly in the builder.
        WriteOptions options = builder.build();

        // Assert – the internal accessor‑factory map now contains the entry.
        // The map is a private field named "accessorFactories" inside WriteOptions.
        Field mapField = WriteOptions.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories =
                (Map<String, AccessorFactory>) mapField.get(options);

        assertNotNull("Accessor factories map should not be null", accessorFactories);
        assertTrue("Map should contain the key we added", accessorFactories.containsKey("mockFactory"));
        assertSame("The stored factory should be the same instance we added",
                mockFactory, accessorFactories.get("mockFactory"));
    }
}
