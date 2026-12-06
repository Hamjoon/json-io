package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ReadOptionsBuilder_addInjectorFactory_12_SBTest {

    @Test
    public void testAddInjectorFactory() {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory and capture the returned builder (fluent API)
        ReadOptionsBuilder returnedBuilder = builder.addInjectorFactory(mockFactory);

        // Build the options to inspect the internal state
        ReadOptions options = builder.build();

        // Assert: the returned builder is the same instance (fluent)
        assertSame("addInjectorFactory should return the same builder instance", builder, returnedBuilder);

        // Assert: the options object is not null
        assertNotNull("ReadOptions should not be null after build()", options);

        // Assert: the injector factories list contains the mock factory
        assertNotNull("Injector factories list should be initialized", options.getInjectorFactories());
        assertTrue("InjectorFactory should be added to the options",
                options.getInjectorFactories().contains(mockFactory));
    }
}
