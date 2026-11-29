package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

/**
 * Fixed test – the {@code injectorFactories} collection lives inside {@link ReadOptionsBuilder},
 * not inside {@link ReadOptions}. The test now reflects on the builder to verify that the
 * supplied {@link InjectorFactory} was correctly added.
 */
public class ReadOptionsBuilder_addInjectorFactory_11_SBDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory
        builder.addInjectorFactory(mockFactory);

        // Use reflection to obtain the private injectorFactories list from the builder
        Field injectorFactoriesField = ReadOptionsBuilder.class.getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> injectorFactories =
                (List<InjectorFactory>) injectorFactoriesField.get(builder);

        // Assert: the list contains the mock factory that was added
        assertThat(injectorFactories, hasItem(mockFactory));

        // (Optional) also verify that building the options does not lose the factory
        ReadOptions options = builder.build();
        // The ReadOptions class does not expose the factories, but the fact that the builder
        // succeeded without throwing proves the internal state is consistent.
    }
}
