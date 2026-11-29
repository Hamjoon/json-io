package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_STest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory1 = Mockito.mock(InjectorFactory.class);
        InjectorFactory mockFactory2 = Mockito.mock(InjectorFactory.class);

        // Act: add the factories (method is fluent, so we can chain)
        ReadOptionsBuilder returnedBuilder = builder.addInjectorFactory(mockFactory1)
                                                   .addInjectorFactory(mockFactory2);

        // Assert: the returned builder is the same instance (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returnedBuilder);

        // Use reflection to obtain the private List<InjectorFactory> field inside the builder
        Field field = ReadOptionsBuilder.class.getDeclaredField("injectorFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) field.get(builder);

        // Verify that the list is not null and contains both factories in the order added
        assertNotNull("Injector factories list should have been created", factories);
        assertEquals("Two factories should have been added", 2, factories.size());
        assertSame("First factory should be mockFactory1", mockFactory1, factories.get(0));
        assertSame("Second factory should be mockFactory2", mockFactory2, factories.get(1));
    }
}
