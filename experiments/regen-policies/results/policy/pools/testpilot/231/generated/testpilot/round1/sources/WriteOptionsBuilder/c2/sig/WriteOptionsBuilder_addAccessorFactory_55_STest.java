package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // Assert: the internal map of accessor factories contains the entry we added
        Field field = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories = (Map<String, AccessorFactory>) field.get(builder);

        assertNotNull("Accessor factories map should not be null", accessorFactories);
        assertThat("Accessor factories map should contain the added factory",
                accessorFactories, hasEntry(factoryName, mockFactory));
    }
}
