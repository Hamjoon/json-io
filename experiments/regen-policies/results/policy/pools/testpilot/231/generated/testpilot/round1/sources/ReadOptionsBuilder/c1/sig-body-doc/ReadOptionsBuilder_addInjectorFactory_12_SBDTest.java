package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertSame;

public class ReadOptionsBuilder_addInjectorFactory_12_SBDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange – create a mock InjectorFactory
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act – add the factory to a new builder and capture the returned builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Verify that the builder returns itself for fluent chaining
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Build the ReadOptions instance that holds the internal list
        Object readOptions = builder.build();   // the concrete type is ReadOptions, but we keep it as Object

        // Use reflection to obtain the private 'injectorFactories' list from the built options
        Field listField = readOptions.getClass().getDeclaredField("injectorFactories");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) listField.get(readOptions);

        // Assert that the list now contains the mock factory we added
        assertThat("injectorFactories should contain the added factory", factories, hasItem(mockFactory));
    }
}
