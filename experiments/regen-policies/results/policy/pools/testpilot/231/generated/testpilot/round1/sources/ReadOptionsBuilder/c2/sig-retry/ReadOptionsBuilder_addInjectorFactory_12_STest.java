package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ReadOptionsBuilder#addInjectorFactory(InjectorFactory)}.
 */
public class ReadOptionsBuilder_addInjectorFactory_12_STest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder
        builder.addInjectorFactory(mockFactory);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions must contain exactly the factory we added.
        // The ReadOptions class does not expose a public getter for the injector factories,
        // so we obtain the list via reflection.
        Field factoriesField = ReadOptions.class.getDeclaredField("injectorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) factoriesField.get(options);

        assertNotNull("Injector factories list should not be null", factories);
        assertThat("Injector factories list should contain the added factory",
                factories, contains(mockFactory));
        assertThat("Injector factories list size should be 1 after a single addition",
                factories.size(), is(1));
    }
}
