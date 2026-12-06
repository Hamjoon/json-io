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

        // Use reflection to obtain the internal accessor‑factory map from WriteOptions
        Field mapField = WriteOptions.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorMap = (Map<String, AccessorFactory>) mapField.get(options);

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
