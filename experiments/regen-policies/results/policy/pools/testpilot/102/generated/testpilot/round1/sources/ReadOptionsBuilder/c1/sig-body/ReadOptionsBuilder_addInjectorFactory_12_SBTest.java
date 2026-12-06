package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_SBTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory and capture the returned builder
        ReadOptionsBuilder returnedBuilder = builder.addInjectorFactory(mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions instance to inspect its internal state
        Object readOptions = builder.build(); // ReadOptions is package‑private, so we keep it as Object

        // Use reflection to obtain the private List<InjectorFactory> injectorFactories field
        Field injectorFactoriesField = readOptions.getClass().getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> injectorFactories = (List<InjectorFactory>) injectorFactoriesField.get(readOptions);

        // Verify that the list contains exactly the mock factory we added
        assertNotNull("injectorFactories list should not be null", injectorFactories);
        assertEquals("injectorFactories list should contain exactly one element", 1, injectorFactories.size());
        assertSame("The injector factory in the list should be the one we added", mockFactory, injectorFactories.get(0));
    }
}
