package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_11_SBTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a List<InjectorFactory> named 'injectorFactories'
        Field factoriesField = options.getClass().getDeclaredField("injectorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) factoriesField.get(options);

        // Capture the size before adding the mock
        int sizeBefore = factories != null ? factories.size() : 0;

        // Act: add the mock factory
        builder.addInjectorFactory(mockFactory);

        // Re‑read the list after the addition (the same list instance is used)
        @SuppressWarnings("unchecked")
        List<InjectorFactory> updatedFactories = (List<InjectorFactory>) factoriesField.get(options);

        // Assert: the list should not be null
        assertNotNull("Injector factories list should not be null", updatedFactories);

        // Assert: the size should have increased by exactly one
        assertEquals("Injector factories list size should increase by one after adding",
                sizeBefore + 1, updatedFactories.size());

        // Assert: the list must contain the mock instance we added
        assertTrue("The stored factories should contain the mock instance that was added",
                updatedFactories.contains(mockFactory));
    }
}
