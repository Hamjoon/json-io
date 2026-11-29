package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_12_STest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        final String testKey = "myTestFactory";

        // Obtain the private static map that holds permanent factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> permanentMap = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean start – remove any previous entry with the same key
        AccessorFactory previous = permanentMap.remove(testKey);

        try {
            // Create a simple dummy factory that satisfies the abstract contract
            AccessorFactory dummyFactory = new AccessorFactory() {
                @Override
                public Accessor buildAccessor(Field field,
                                              Map<Class<?>, Map<String, String>> classToFieldMap,
                                              String something) {
                    // Not needed for this test – just return null
                    return null;
                }
            };

            // Call the method under test
            WriteOptionsBuilder.addPermanentAccessorFactory(testKey, dummyFactory);

            // Verify that the factory was stored correctly
            assertTrue("Permanent map should contain the added key", permanentMap.containsKey(testKey));
            assertSame("Stored factory should be the same instance that was added",
                    dummyFactory, permanentMap.get(testKey));
        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (previous != null) {
                permanentMap.put(testKey, previous);
            } else {
                permanentMap.remove(testKey);
            }
        }
    }
}
