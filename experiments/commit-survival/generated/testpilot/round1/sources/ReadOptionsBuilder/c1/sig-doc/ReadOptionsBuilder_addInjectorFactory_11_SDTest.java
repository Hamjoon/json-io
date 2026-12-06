package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_11_SDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange – create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act – add the mock factory and capture the returned builder
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addInjectorFactory should return the same builder instance for chaining", builder, returned);

        // Assert – the internal injectorFactories list now contains the mock (via reflection)
        Field listField = ReadOptionsBuilder.class.getDeclaredField("injectorFactories");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) listField.get(builder);
        assertNotNull("Injector factories list should not be null", factories);
        assertTrue("Injector factories list should contain the added factory", factories.contains(mockFactory));

        // Additionally verify that the built ReadOptions also carries the factory
        ReadOptions options = builder.build();
        Field optsField = ReadOptions.class.getDeclaredField("injectorFactories");
        optsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> optsFactories = (List<InjectorFactory>) optsField.get(options);
        assertNotNull("ReadOptions injector factories list should not be null", optsFactories);
        assertTrue("ReadOptions should contain the added injector factory", optsFactories.contains(mockFactory));
    }
}
