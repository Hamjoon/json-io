package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_SDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock injector factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory and capture the returned builder
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the private list that stores injector factories
        Field field = ReadOptionsBuilder.class.getDeclaredField("injectorFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) field.get(builder);

        // Verify that the list now contains exactly the mock we added
        assertNotNull("Injector factories list should not be null", factories);
        assertEquals("Injector factories list should contain one element", 1, factories.size());
        assertSame("The stored factory should be the mock we added", mockFactory, factories.get(0));
    }
}
