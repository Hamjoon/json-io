package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_13_SDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange – create a mock AccessorFactory and a unique name
        String factoryName = "myTestFactory";
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Act – register the factory permanently
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);

        // Build a fresh WriteOptions instance – it should contain the registered factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();   // <-- use the public constructor
        WriteOptions options = builder.build();

        // The WriteOptions class does not expose its accessor‑factory map publicly,
        // so we obtain it via reflection.
        Field mapField = WriteOptions.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorMap = (Map<String, AccessorFactory>) mapField.get(options);

        // Assert – the map contains the factory under the expected name
        assertNotNull("Accessor map should not be null", accessorMap);
        assertTrue("Accessor map should contain the registered factory name",
                accessorMap.containsKey(factoryName));
        assertSame("The stored factory should be the same instance that was registered",
                mockFactory, accessorMap.get(factoryName));

        // Clean‑up – remove the permanent entry so other tests are not affected
        accessorMap.remove(factoryName);
    }
}
