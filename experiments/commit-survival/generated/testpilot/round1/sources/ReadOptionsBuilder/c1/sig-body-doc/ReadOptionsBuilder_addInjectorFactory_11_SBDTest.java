package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.Mockito;

public class ReadOptionsBuilder_addInjectorFactory_11_SBDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'injectorFactories' list
        Field factoriesField = options.getClass().getDeclaredField("injectorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) factoriesField.get(options);

        // Verify that the list now contains the mock factory we added
        assertNotNull("injectorFactories list should not be null", factories);
        assertTrue("injectorFactories should contain the added factory", factories.contains(mockFactory));
    }
}
