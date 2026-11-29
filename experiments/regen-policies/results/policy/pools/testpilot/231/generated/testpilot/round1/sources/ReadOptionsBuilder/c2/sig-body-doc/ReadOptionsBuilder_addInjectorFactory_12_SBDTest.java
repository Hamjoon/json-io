package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

public class ReadOptionsBuilder_addInjectorFactory_12_SBDTest {

    @Test
    public void testAddInjectorFactory() {
        // Arrange: create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory and capture the returned builder
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert: the method returns the same builder (for chaining)
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        try {
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // The options object should have a private List<InjectorFactory> called 'injectorFactories'
            Field factoriesField = options.getClass().getDeclaredField("injectorFactories");
            factoriesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<InjectorFactory> factories = (List<InjectorFactory>) factoriesField.get(options);

            // Verify that the list now contains the mock factory we added
            assertThat("injectorFactories should contain the added factory", factories, hasItem(mockFactory));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying injectorFactories: " + e);
        }
    }
}
