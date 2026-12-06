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

        // Assert 2: the internal map that stores accessor factories now contains the entry we added.
        // The exact field name is an implementation detail, so we locate the appropriate Map field via reflection.
        boolean found = false;
        for (Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (!Map.class.isAssignableFrom(field.getType())) {
                continue;                     // not a Map – skip
            }
            field.setAccessible(true);
            try {
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) field.get(builder);
                if (map == null) {
                    continue;                 // null map – skip
                }
                // Heuristic: the map should contain our key and the value should be the mock factory.
                if (map.containsKey(factoryName) && map.get(factoryName) == mockFactory) {
                    found = true;
                    break;
                }
            } catch (IllegalAccessException e) {
                fail("Unable to access field '" + field.getName() + "': " + e);
            }
        }

        assertTrue("WriteOptionsBuilder should store the added AccessorFactory in an internal Map",
                found);
    }
}
