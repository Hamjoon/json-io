package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_11_SBTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory and capture the returned builder
        ReadOptionsBuilder returnedBuilder = builder.addInjectorFactory(mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returnedBuilder);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, inspect the 'injectorFactories' list
        Field injectorFactoriesField = options.getClass().getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> injectorFactories = (List<InjectorFactory>) injectorFactoriesField.get(options);

        // Verify that the list now contains the mock factory we added (it may also contain defaults)
        assertThat("injectorFactories should contain the added factory", injectorFactories,
                hasItem(mockFactory));

        // Ensure that at least one factory is present (the mock we added)
        assertTrue("injectorFactories should have at least one element", injectorFactories.size() >= 1);
    }
}
