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

        // -----------------------------------------------------------------
        // The original test accessed a private field called "accessorFactories",
        // but the actual implementation uses a different name.  To keep the test
        // robust we locate the map reflectively by searching for a Map field
        // that contains the entry we just added.
        // -----------------------------------------------------------------
        Map<String, AccessorFactory> factoriesMap = null;
        Field factoriesField = null;

        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, AccessorFactory> candidate = (Map<String, AccessorFactory>) f.get(builder);
                if (candidate != null && candidate.containsKey("myFactory")) {
                    factoriesMap = candidate;
                    factoriesField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the map that stores accessor factories", factoriesField);
        assertNotNull("The accessor factories map should have been initialised", factoriesMap);
        assertThat("The accessor factories map should contain the added factory",
                factoriesMap, hasEntry("myFactory", mockFactory));
    }
}
