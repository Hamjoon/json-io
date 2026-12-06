package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addAccessorFactory_55_STest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // Act: add the mock factory to the builder
        builder.addAccessorFactory(factoryName, mockFactory);

        // The builder stores the factories inside its internal WriteOptions instance.
        // First obtain that WriteOptions instance, then the map that holds the factories.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        Field factoriesField = writeOptions.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories =
                (Map<String, AccessorFactory>) factoriesField.get(writeOptions);

        // Assert: the internal map of accessor factories contains the entry we added
        assertNotNull("Accessor factories map should not be null", accessorFactories);
        assertThat("Accessor factories map should contain the added factory",
                accessorFactories, hasEntry(factoryName, mockFactory));
    }
}
