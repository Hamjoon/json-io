package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.CustomReader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code readWithFactoryIfExists(Object, Type)} method of {@link ObjectResolver}.
 * The test creates a concrete subclass that exposes the method, injects a mocked {@link Injector}
 * that returns a mocked {@link CustomReader} factory, and verifies that the factory is invoked
 * and its result is returned. It also verifies the behaviour when no factory is registered.
 */
public class ObjectResolver_readWithFactoryIfExists_6_SDTest {

    /**
     * Subclass of {@link ObjectResolver} that makes the protected method public for testing.
     */
    private static class TestableResolver extends ObjectResolver {
        public Object callReadWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange ------------------------------------------------------------
        TestableResolver resolver = new TestableResolver();

        // Mock the Injector that ObjectResolver uses internally
        Injector mockInjector = Mockito.mock(Injector.class);

        // Use reflection to replace the private 'injector' field inside ObjectResolver
        Field injectorField = ObjectResolver.class.getDeclaredField("injector");
        injectorField.setAccessible(true);
        injectorField.set(resolver, mockInjector);

        // Mock a CustomReader factory that will be returned by the injector
        CustomReader mockFactory = Mockito.mock(CustomReader.class);
        String factoryResult = "created-by-factory";
        Mockito.when(mockFactory.read(Mockito.any(), Mockito.any()))
               .thenReturn(factoryResult);

        // When the injector is asked for a factory for any type, return the mockFactory
        Mockito.when(mockInjector.getFactory(Mockito.any()))
               .thenReturn(mockFactory);

        // Act ----------------------------------------------------------------
        // Call the method with a dummy object and a dummy type (String.class)
        Object resultWhenFactoryExists = resolver.callReadWithFactoryIfExists("dummy-json", String.class);

        // Now configure the injector to return null (no factory) and call again
        Mockito.when(mockInjector.getFactory(Mockito.any()))
               .thenReturn(null);
        Object resultWhenNoFactory = resolver.callReadWithFactoryIfExists("dummy-json", String.class);

        // Assert -------------------------------------------------------------
        // The result should be the value returned by the mock factory
        assertThat(resultWhenFactoryExists, is(factoryResult));

        // When no factory is present the method should return null
        assertThat(resultWhenNoFactory, is(nullValue()));
    }
}
