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
    public void testAddInjectorFactory() {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder
        builder.addInjectorFactory(mockFactory);

        // Assert: the internal list of injector factories contains the mock
        try {
            Field field = ReadOptionsBuilder.class.getDeclaredField("injectorFactories");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<InjectorFactory> factories = (List<InjectorFactory>) field.get(builder);

            assertNotNull("Injector factories list should not be null", factories);
            assertEquals("Exactly one injector factory should have been added", 1, factories.size());
            assertTrue("The added injector factory should be present in the list", factories.contains(mockFactory));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing injectorFactories field: " + e);
        }
    }
}
