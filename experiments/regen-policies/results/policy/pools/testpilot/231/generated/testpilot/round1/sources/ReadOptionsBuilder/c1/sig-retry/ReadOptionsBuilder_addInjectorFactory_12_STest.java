package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addInjectorFactory(InjectorFactory)}.
 */
public class ReadOptionsBuilder_addInjectorFactory_12_STest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder and build the options object
        builder.addInjectorFactory(mockFactory);
        ReadOptions options = builder.build();

        // Assert: the internal list of injector factories in the built ReadOptions
        // now contains the mock. The field lives in ReadOptions, not in the builder.
        Field field = ReadOptions.class.getDeclaredField("injectorFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) field.get(options);

        assertNotNull("Injector factories list should not be null", factories);
        assertEquals("Injector factories list should contain exactly one element", 1, factories.size());
        assertSame("The added factory should be the same instance as the mock",
                mockFactory, factories.get(0));
    }
}
