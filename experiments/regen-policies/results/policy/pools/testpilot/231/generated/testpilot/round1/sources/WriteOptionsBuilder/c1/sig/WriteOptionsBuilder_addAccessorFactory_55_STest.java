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

/**
 * Tests for {@link WriteOptionsBuilder#addAccessorFactory(String, AccessorFactory)}.
 */
public class WriteOptionsBuilder_addAccessorFactory_55_STest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Act: add the factory under a specific name
        WriteOptionsBuilder returned = builder.addAccessorFactory("myFactory", mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the private map that stores the factories
        Field factoriesField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesMap = (Map<String, AccessorFactory>) factoriesField.get(builder);

        // Verify that the map is not null and contains the expected entry
        assertNotNull("The accessorFactories map should have been initialised", factoriesMap);
        assertThat("The accessorFactories map should contain the added factory",
                factoriesMap, hasEntry("myFactory", mockFactory));
    }
}
