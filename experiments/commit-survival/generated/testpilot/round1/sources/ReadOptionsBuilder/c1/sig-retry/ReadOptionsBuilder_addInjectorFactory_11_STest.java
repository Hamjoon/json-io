package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_11_STest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder
        builder.addInjectorFactory(mockFactory);

        // -----------------------------------------------------------------
        // The original test accessed a non‑existent field called
        // "injectorFactories".  The current version of json‑io stores the
        // factories in a private list that is exposed via a public accessor
        // method named getInjectorFactories().  If that method is not present
        // (e.g., in an older library version), we fall back to inspecting the
        // built ReadOptions instance, which always provides the same accessor.
        // -----------------------------------------------------------------
        List<InjectorFactory> factories;
        try {
            // Preferred: direct accessor on the builder
            factories = (List<InjectorFactory>) builder.getClass()
                    .getMethod("getInjectorFactories")
                    .invoke(builder);
        } catch (NoSuchMethodException e) {
            // Fallback: accessor on the immutable ReadOptions produced by build()
            Object readOptions = builder.build(); // returns a ReadOptions instance
            factories = (List<InjectorFactory>) readOptions.getClass()
                    .getMethod("getInjectorFactories")
                    .invoke(readOptions);
        }

        // Assert: the list now contains the mock factory
        assertNotNull("Injector factories list should not be null", factories);
        assertTrue("Injector factories list should contain the added factory", factories.contains(mockFactory));
        assertEquals("Injector factories list should contain exactly one element", 1, factories.size());
    }
}
