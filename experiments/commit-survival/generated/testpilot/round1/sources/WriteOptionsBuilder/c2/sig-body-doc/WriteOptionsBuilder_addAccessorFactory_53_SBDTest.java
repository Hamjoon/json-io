package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addAccessorFactory(String, AccessorFactory)}.
 */
public class WriteOptionsBuilder_addAccessorFactory_53_SBDTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a builder and a mock accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myFactory";

        // Act: add the factory and capture the returned builder
        WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Use reflection to obtain the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to obtain the private accessorFactories map inside WriteOptions
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Verify that the map now contains the added factory under the correct name
        assertThat("accessorFactories map should contain the added factory",
                factories, hasEntry(factoryName, mockFactory));

        // Adding a second factory should not replace the first one
        AccessorFactory secondFactory = Mockito.mock(AccessorFactory.class);
        String secondName = "secondFactory";
        builder.addAccessorFactory(secondName, secondFactory);
        assertThat("accessorFactories map should contain both factories",
                factories, allOf(hasEntry(factoryName, mockFactory), hasEntry(secondName, secondFactory)));
    }
}
