package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addInjectorFactory(InjectorFactory)}.
 */
public class ReadOptionsBuilder_addInjectorFactory_12_STest {

    @Test
    public void testAddInjectorFactory() {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory and build the options
        builder.addInjectorFactory(mockFactory);
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must contain the injected factory
        assertNotNull("ReadOptions should not be null", options);
        assertThat("Injector factories list should contain the added factory",
                options.getInjectorFactories(), Matchers.hasItem(mockFactory));
    }
}
