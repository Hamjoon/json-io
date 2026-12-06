package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_SBDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a mock InjectorFactory
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the factory to a new builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returnedBuilder = builder.addInjectorFactory(mockFactory);
        ReadOptions options = builder.build();

        // Assert: the builder returns itself for chaining
        assertSame("addInjectorFactory should return the same builder instance", builder, returnedBuilder);

        // Use reflection to obtain the private injectorFactories list from ReadOptions
        Field field = ReadOptions.class.getDeclaredField("injectorFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) field.get(options);

        // Verify that the list contains exactly the mock we added
        assertNotNull("injectorFactories list should not be null", factories);
        assertEquals("injectorFactories list should contain exactly one element", 1, factories.size());
        assertSame("The injector factory in the list should be the one we added", mockFactory, factories.get(0));
    }
}
