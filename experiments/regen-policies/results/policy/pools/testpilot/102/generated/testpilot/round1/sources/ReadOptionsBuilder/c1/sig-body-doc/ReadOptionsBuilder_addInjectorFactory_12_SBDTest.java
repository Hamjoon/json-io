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

        // Act: add the factory to a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert: the builder returns itself for chaining
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, inspect the 'injectorFactories' list
        Field factoriesField = options.getClass().getDeclaredField("injectorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) factoriesField.get(options);

        // Verify that the list now contains the mock factory we added
        assertNotNull("injectorFactories list should not be null", factories);
        assertTrue("injectorFactories should contain the added factory", factories.contains(mockFactory));
    }
}
