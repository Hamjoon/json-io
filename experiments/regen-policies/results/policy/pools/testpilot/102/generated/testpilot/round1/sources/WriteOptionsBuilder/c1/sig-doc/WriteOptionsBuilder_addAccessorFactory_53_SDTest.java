package com.cedarsoftware.io;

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
        // Arrange: create a fresh builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // Act: add the factory
        WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, mockFactory);

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("addAccessorFactory should return the same builder instance for chaining",
                builder, returned);

        // Assert 2: the internal accessor‑factory map now contains the entry.
        // The field name used by WriteOptionsBuilder is not part of the public API,
        // so we obtain it via reflection.  The implementation historically uses a
        // field called "accessorFactories".  If that changes, the test will still
        // try a fallback name "accessorFactoryMap".
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        } catch (NoSuchFieldException e) {
            mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactoryMap");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(builder);

        assertNotNull("The accessor‑factory map should not be null after adding a factory", factories);
        assertTrue("The accessor‑factory map should contain the added factory name",
                factories.containsKey(factoryName));
        assertSame("The stored factory should be the same instance that was added",
                mockFactory, factories.get(factoryName));
    }
}
