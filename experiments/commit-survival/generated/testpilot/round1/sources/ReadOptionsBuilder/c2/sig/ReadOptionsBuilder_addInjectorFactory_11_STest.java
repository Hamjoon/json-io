package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_11_STest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert: the builder returns itself (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the private list that stores injector factories
        Field field = ReadOptionsBuilder.class.getDeclaredField("injectorFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) field.get(builder);

        // Verify that the list now contains exactly the mock factory we added
        assertNotNull("Injector factories list should not be null", factories);
        assertEquals("Injector factories list should contain exactly one element", 1, factories.size());
        assertTrue("Injector factories list should contain the added factory", factories.contains(mockFactory));
    }
}
