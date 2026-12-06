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
    public void testAddAccessorFactory() {
        // Arrange: create a fresh builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myMockFactory";

        // Act: add the mock factory
        WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, mockFactory);

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Assert 2: the internal accessorFactories map now contains the entry we added
        try {
            // The field name is inferred from the source comment – it is a private Map<String, AccessorFactory>
            Field mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) mapField.get(builder);

            assertNotNull("accessorFactories map should not be null", map);
            assertTrue("accessorFactories map should contain the added factory name",
                    map.containsKey(factoryName));
            assertSame("The stored factory should be the same instance that was added",
                    mockFactory, map.get(factoryName));
        } catch (NoSuchFieldException e) {
            fail("WriteOptionsBuilder does not have a field named 'accessorFactories': " + e);
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'accessorFactories' field: " + e);
        }
    }
}
