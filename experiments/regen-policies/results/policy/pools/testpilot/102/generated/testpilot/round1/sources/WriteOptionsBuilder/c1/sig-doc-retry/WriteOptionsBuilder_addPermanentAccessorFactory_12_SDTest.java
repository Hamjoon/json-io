package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_addPermanentAccessorFactory_12_SDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Use a unique name to avoid clashes with other tests or prior state.
        String uniqueName = "testFactory_" + System.nanoTime();

        // Create a mock AccessorFactory – the actual behaviour is irrelevant for this test.
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // ----- Act -----------------------------------------------------------
        // Register the mock factory as a permanent accessor factory.
        WriteOptionsBuilder.addPermanentAccessorFactory(uniqueName, mockFactory);

        // Build a fresh WriteOptions instance; it should contain the newly‑added factory.
        // The current version of the library does not expose a static newBuilder() method,
        // so we instantiate the builder directly.
        WriteOptions options = new WriteOptionsBuilder().build();

        // ----- Inspect internal state ----------------------------------------
        // The accessor factories are stored in a private map inside WriteOptions.
        // The exact field name differs between library versions, so we try the
        // two most common names.
        Field mapField;
        try {
            mapField = options.getClass().getDeclaredField("accessorFactories");
        } catch (NoSuchFieldException e) {
            mapField = options.getClass().getDeclaredField("accessorFactoryMap");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(options);

        // ----- Assert ---------------------------------------------------------
        assertNotNull("The accessor‑factory map should be present", factories);
        assertTrue("The map must contain the factory we added", factories.containsKey(uniqueName));
        assertSame("The stored factory instance must be the one we registered",
                mockFactory, factories.get(uniqueName));
    }
}
