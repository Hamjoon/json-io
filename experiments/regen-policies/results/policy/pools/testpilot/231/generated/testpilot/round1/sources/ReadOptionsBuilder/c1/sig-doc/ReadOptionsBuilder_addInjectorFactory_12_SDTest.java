package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_SDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert 1: the method returns the same builder instance (for chaining)
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Assert 2: the internal injector factory list now contains the mock factory
        // The field name in ReadOptionsBuilder is "injectorFactories"
        Field field = ReadOptionsBuilder.class.getDeclaredField("injectorFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) field.get(builder);

        assertNotNull("Injector factories list should not be null", factories);
        assertTrue("Injector factories list should contain the added factory", factories.contains(mockFactory));
    }
}
