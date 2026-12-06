package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addInjectorFactory(InjectorFactory)}.
 */
public class ReadOptionsBuilder_addInjectorFactory_12_STest {

    @Test
    public void testAddInjectorFactory() {
        // Arrange: create a fresh builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder
        builder.addInjectorFactory(mockFactory);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions must contain exactly the factory we added
        assertNotNull("ReadOptions should not be null", options);
        assertThat("Injector factories list should contain the added factory",
                options.getInjectorFactories(), contains(mockFactory));
        assertThat("Injector factories list size should be 1 after a single addition",
                options.getInjectorFactories().size(), is(1));
    }
}
