package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_SBTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert: the builder returns itself (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal ReadOptions instance
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The ReadOptions class holds a collection named injectorFactories
        Field injectorFactoriesField = options.getClass().getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<InjectorFactory> injectorFactories = (Collection<InjectorFactory>) injectorFactoriesField.get(options);

        // Verify that the collection contains the mock factory we added
        assertTrue("injectorFactories should contain the added InjectorFactory",
                injectorFactories.contains(mockFactory));
    }
}
