package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_SDTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a fresh builder and a test accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory testFactory = new IsMethodAccessorFactory();
        String factoryName = "customIsFactory";

        // Act: add the accessor factory
        WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, testFactory);

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Assert 2: the internal accessor‑factory map now contains the entry we added.
        // The map lives inside the WriteOptions object produced by the builder.
        WriteOptions options = builder.build();

        // The WriteOptions class keeps its factories in a private field named
        // "accessorFactories". Use reflection to obtain it.
        Field mapField = WriteOptions.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(options);

        assertNotNull("The accessorFactories map should not be null", factories);
        assertTrue("The accessorFactories map should contain the added factory name",
                factories.containsKey(factoryName));
        assertSame("The stored factory should be the same instance that was added",
                testFactory, factories.get(factoryName));
    }
}
