package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAccessorFactory_13_SDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Arrange – create a unique name and a mock AccessorFactory
        String factoryName = "unitTestFactory";
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Act – add the factory permanently and build a WriteOptions instance
        WriteOptionsBuilder.addPermanentAccessorFactory(factoryName, mockFactory);
        WriteOptions options = new WriteOptionsBuilder().build();

        // Assert – the built WriteOptions must contain the factory we added
        // The WriteOptions class keeps its factories in a private field named "accessorFactories"
        Field factoriesField = WriteOptions.class.getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factoriesMap = (Map<String, AccessorFactory>) factoriesField.get(options);

        assertNotNull("Accessor factories map should not be null", factoriesMap);
        assertTrue("Factories map should contain the added factory name",
                factoriesMap.containsKey(factoryName));
        assertSame("Factory instance in the map should be the one we added",
                mockFactory, factoriesMap.get(factoryName));

        // Clean‑up – remove the permanent entry so other tests are not affected
        // The permanent factories are stored in a private static field of WriteOptionsBuilder
        Field permanentField = WriteOptionsBuilder.class.getDeclaredField("permanentAccessorFactories");
        permanentField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> permanentMap = (Map<String, AccessorFactory>) permanentField.get(null);
        permanentMap.remove(factoryName);
    }
}
