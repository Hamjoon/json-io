package com.cedarsoftware.io;

import com.cedarsoftware.util.reflect.ClassFactory;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link Resolver#createInstanceUsingClassFactory(Class, JsonObject)}.
 */
public class Resolver_createInstanceUsingClassFactory_12_STest {

    // Simple dummy class used for instantiation verification
    public static class DummyClass {
        // no‑arg constructor
        public DummyClass() {}
    }

    /**
     * Minimal concrete Resolver implementation required for testing.
     * The abstract methods are implemented with the default Java behaviour.
     */
    private static class TestResolver extends Resolver {
        @Override
        public Class<?> resolveClass(String className) throws ClassNotFoundException {
            return Class.forName(className);
        }

        @Override
        public Class<?> resolveClass(Class<?> clazz) {
            return clazz;
        }
    }

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // Arrange – create a Resolver and a JsonObject
        Resolver resolver = new TestResolver();
        JsonObject jsonObj = new JsonObject();

        // Mock a ClassFactory that returns a known DummyClass instance
        ClassFactory mockFactory = Mockito.mock(ClassFactory.class);
        DummyClass expectedInstance = new DummyClass();
        Mockito.when(mockFactory.newInstance(DummyClass.class, jsonObj)).thenReturn(expectedInstance);

        // Inject the mock factory into the Resolver (the field is package‑private)
        Field factoryField = Resolver.class.getDeclaredField("classFactory");
        factoryField.setAccessible(true);
        factoryField.set(resolver, mockFactory);

        // Act – invoke the method under test
        Object actual = resolver.createInstanceUsingClassFactory(DummyClass.class, jsonObj);

        // Assert – the resolver should have delegated to the mock factory
        assertSame("Resolver should return the instance supplied by the ClassFactory",
                expectedInstance, actual);
        Mockito.verify(mockFactory, Mockito.times(1))
                .newInstance(DummyClass.class, jsonObj);

        // -----------------------------------------------------------------
        // Now verify the behaviour when no ClassFactory is configured
        // -----------------------------------------------------------------
        // Remove the factory (set to null)
        factoryField.set(resolver, null);

        // Act – call again with no factory
        Object withoutFactory = resolver.createInstanceUsingClassFactory(DummyClass.class, jsonObj);

        // Assert – should be null because there is no factory to create the instance
        assertNull("When no ClassFactory is set, createInstanceUsingClassFactory should return null",
                withoutFactory);
    }
}
