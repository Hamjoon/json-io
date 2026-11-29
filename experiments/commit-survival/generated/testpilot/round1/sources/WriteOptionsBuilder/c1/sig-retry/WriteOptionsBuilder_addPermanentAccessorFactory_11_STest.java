package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_11_STest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange – create a mock AccessorFactory and a unique name
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "unitTestFactory_" + System.nanoTime();

        // Act – register the factory permanently
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // Build a fresh WriteOptions instance to see the factory in effect
        WriteOptions options = new WriteOptionsBuilder().build();

        // -----------------------------------------------------------------
        // Find the internal accessor‑factory map via reflection.
        // The exact field name may change between library versions, so we
        // locate the first Map field that contains our registered key.
        // -----------------------------------------------------------------
        Map<String, AccessorFactory> accessorMap = null;
        for (Field f : WriteOptions.class.getDeclaredFields()) {
            if (!Map.class.isAssignableFrom(f.getType())) {
                continue;
            }
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, AccessorFactory> candidate = (Map<String, AccessorFactory>) f.get(options);
            if (candidate != null && candidate.containsKey(factoryName)) {
                accessorMap = candidate;
                break;
            }
        }

        assertNotNull("Could not locate the accessor‑factory map containing the registered factory",
                accessorMap);

        // Assert – the map contains the factory under the given name and the instance is the same
        assertThat("Accessor map should contain the registered factory name", accessorMap, hasKey(factoryName));
        assertSame("The stored factory should be the same instance that was registered",
                mockFactory, accessorMap.get(factoryName));

        // Cleanup – remove the permanent entry so it does not affect other tests
        try {
            Field permField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ACCESSOR_FACTORIES");
            permField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, AccessorFactory> permMap = (Map<String, AccessorFactory>) permField.get(null);
            permMap.remove(factoryName);
        } catch (NoSuchFieldException ignored) {
            // If the internal field name changes, the test will still have verified the behavior;
            // we simply cannot clean up in that case.
        }
    }
}
