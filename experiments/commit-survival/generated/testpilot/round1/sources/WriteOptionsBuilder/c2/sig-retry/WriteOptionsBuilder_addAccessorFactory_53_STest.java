package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#addAccessorFactory(String, AccessorFactory)}.
 */
public class WriteOptionsBuilder_addAccessorFactory_53_STest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myFactory";

        // Act: add the accessor factory
        WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Use reflection to locate the private map that stores factories.
        // The exact field name may differ between library versions, so we locate the first
        // field of type java.util.Map that is declared in WriteOptionsBuilder.
        Field factoriesField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                factoriesField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal Map field that stores accessor factories", factoriesField);
        factoriesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesMap = (Map<String, AccessorFactory>) factoriesField.get(builder);

        // Verify the map is not null and contains the expected entry
        assertNotNull("Internal accessor factories map should not be null", factoriesMap);
        assertTrue("Map should contain the added factory name", factoriesMap.containsKey(factoryName));
        assertSame("Map should contain the exact AccessorFactory instance that was added",
                mockFactory, factoriesMap.get(factoryName));
    }
}
