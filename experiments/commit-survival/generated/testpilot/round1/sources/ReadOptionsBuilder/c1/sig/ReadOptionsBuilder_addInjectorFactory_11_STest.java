package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_11_STest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = org.mockito.Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder
        builder.addInjectorFactory(mockFactory);

        // Assert: the internal list of injector factories now contains the mock
        Field field = ReadOptionsBuilder.class.getDeclaredField("injectorFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) field.get(builder);

        assertNotNull("Injector factories list should not be null", factories);
        assertTrue("Injector factories list should contain the added factory", factories.contains(mockFactory));
        assertEquals("Injector factories list should contain exactly one element", 1, factories.size());
    }
}
