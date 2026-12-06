package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_STest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myFactory";

        // Act
        WriteOptionsBuilder returned = builder.addAccessorFactory(factoryName, mockFactory);

        // Assert fluent API
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // Locate the internal map that stores accessor factories.
        // The exact field name may vary between library versions, so we
        // search for any Map<String, AccessorFactory> field and then
        // verify that the expected entry is present in *one* of them.
        // -----------------------------------------------------------------
        Field[] fields = WriteOptionsBuilder.class.getDeclaredFields();
        boolean found = false;
        for (Field f : fields) {
            // We are only interested in fields that are assignable from Map
            if (!Map.class.isAssignableFrom(f.getType())) {
                continue;
            }

            // Make the field accessible and read its value
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<?, ?> map = (Map<?, ?>) f.get(builder);
            if (map == null) {
                continue;
            }

            // Check that the map has the expected generic key/value types.
            // Since generic type information is erased at runtime, we perform a
            // best‑effort check: the map must contain a String key and an
            // AccessorFactory value for the key we added.
            if (map.containsKey(factoryName)) {
                Object value = map.get(factoryName);
                if (value instanceof AccessorFactory) {
                    // Verify that the stored instance is exactly the mock we added
                    assertSame("Factory map should contain the exact factory instance that was added",
                               mockFactory, value);
                    found = true;
                    break;
                }
            }
        }

        // If we did not locate a suitable map, the test should fail with a clear
        // message indicating that the internal representation has changed.
        assertTrue("Could not locate a map containing the added accessor factory; " +
                   "the internal structure of WriteOptionsBuilder may have changed.", found);
    }
}
