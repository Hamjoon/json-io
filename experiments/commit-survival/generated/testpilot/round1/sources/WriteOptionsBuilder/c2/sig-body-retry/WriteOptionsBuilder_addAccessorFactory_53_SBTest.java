package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class WriteOptionsBuilder_addAccessorFactory_53_SBTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange – create a builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myFactory";

        // Act – add the factory and capture the returned builder (should be the same instance)
        WriteOptionsBuilder returnedBuilder = builder.addAccessorFactory(factoryName, mockFactory);

        // Build the WriteOptions instance (not needed for the map check, but kept for completeness)
        WriteOptions options = builder.build();

        // Assert – the builder returns itself for fluent chaining
        assertSame("addAccessorFactory should return the same builder instance", builder, returnedBuilder);

        // Use reflection to obtain the private accessorFactories map from the builder
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories =
                (Map<String, AccessorFactory>) mapField.get(builder);

        // Verify that the map contains the factory under the expected name
        assertThat("accessorFactories should contain the added factory",
                accessorFactories, hasEntry(factoryName, mockFactory));
    }
}
