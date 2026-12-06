package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_SDTest {

    @Test
    public void testAddInjectorFactory() {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder
        builder.addInjectorFactory(mockFactory);

        // Build the ReadOptions instance – this is the public way to obtain the configured factories
        ReadOptions options = builder.build();

        // Assert: the ReadOptions contains the mock injector factory
        List<InjectorFactory> factories = options.getInjectorFactories();

        assertNotNull("Injector factories list should not be null", factories);
        assertEquals("Exactly one injector factory should have been added", 1, factories.size());
        assertTrue("The added injector factory should be present in the list", factories.contains(mockFactory));
    }
}
