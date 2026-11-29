package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasEntry;

public class WriteOptionsBuilder_addAccessorFactory_53_SBTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myFactory";

        // Act: add the accessor factory
        WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, mockFactory);

        // Assert: the builder returns itself (fluent API)
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal WriteOptions and its accessorFactories map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesMap = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Verify that the map contains the newly added factory
        assertThat("accessorFactories map should contain the added factory",
                factoriesMap, hasEntry(factoryName, mockFactory));
    }
}
