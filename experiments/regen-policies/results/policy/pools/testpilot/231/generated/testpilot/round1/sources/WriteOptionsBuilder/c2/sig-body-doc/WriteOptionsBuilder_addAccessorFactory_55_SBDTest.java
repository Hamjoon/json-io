package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addAccessorFactory_55_SBDTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange – create a builder and a mock accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Act – add the mock factory under a custom name
        builder.addAccessorFactory("customFactory", mockFactory);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'accessorFactories' map
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Assert – the map contains our entry and it is the first entry (LinkedHashMap preserves order)
        assertNotNull("Accessor factories map should not be null", factories);
        assertThat("Map should contain the custom factory name", factories.keySet(), hasItem("customFactory"));
        assertEquals("Factory instance should be the one we added", mockFactory, factories.get("customFactory"));

        // Verify ordering – the first entry must be the one we just added
        Iterator<String> iterator = factories.keySet().iterator();
        assertTrue("Map should have at least one entry", iterator.hasNext());
        String firstKey = iterator.next();
        assertEquals("The first factory in the chain should be the newly added one", "customFactory", firstKey);
    }
}
