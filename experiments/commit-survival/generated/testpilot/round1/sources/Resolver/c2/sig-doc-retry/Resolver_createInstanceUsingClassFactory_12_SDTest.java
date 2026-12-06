package com.cedarsoftware.io;

import com.cedarsoftware.util.ClassFactory;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_createInstanceUsingClassFactory_12_SDTest {

    // simple POJO used for the test
    public static class Dummy {
        // no‑arg constructor is enough
    }

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a JsonObject that will be passed to the resolver
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();

        // ------------------------------------------------------------
        // Arrange – create a mock ClassFactory that pretends to be
        //           associated with Dummy.class
        // ------------------------------------------------------------
        ClassFactory mockFactory = Mockito.mock(ClassFactory.class);
        Dummy expectedInstance = new Dummy();

        // the factory should return our dummy instance when asked
        Mockito.when(mockFactory.newInstance(Dummy.class)).thenReturn(expectedInstance);
        // indicate that the factory has already fully loaded the object
        Mockito.when(mockFactory.isObjectFinal()).thenReturn(true);
        // we do not care about load() – it should never be called when
        // isObjectFinal() returns true
        Mockito.doThrow(new AssertionError("load() must not be called"))
               .when(mockFactory).load(Mockito.any(), Mockito.any());

        // Register the mock factory with the Resolver (static helper)
        Resolver.addClassFactory(Dummy.class, mockFactory);

        try {
            // ------------------------------------------------------------
            // Act – invoke the method under test (instance method)
            // ------------------------------------------------------------
            Resolver resolver = new Resolver();
            Object actual = resolver.createInstanceUsingClassFactory(Dummy.class, json);

            // ------------------------------------------------------------
            // Assert – the returned object is the one produced by the factory
            // ------------------------------------------------------------
            assertSame("Resolver should return the instance created by the ClassFactory",
                       expectedInstance, actual);

            // ------------------------------------------------------------
            // Assert – because the factory reported isObjectFinal() == true,
            //          the JsonObject must be marked as finished so that
            //          no further processing occurs.
            // ------------------------------------------------------------
            // JsonObject does not expose a public getter for the flag, so we
            // use reflection to read the private field.
            Field finishedField = JsonObject.class.getDeclaredField("finished");
            finishedField.setAccessible(true);
            boolean finished = (boolean) finishedField.get(json);
            assertTrue("JsonObject should be marked as finished when the factory is final",
                       finished);

            // ------------------------------------------------------------
            // Verify – load() was never invoked
            // ------------------------------------------------------------
            Mockito.verify(mockFactory, Mockito.never()).load(Mockito.any(), Mockito.any());
        } finally {
            // Clean‑up: remove the mock factory so other tests are not affected.
            // The Resolver class does not expose a public remove method, so we
            // clear the entry via reflection.
            Field factoriesField = Resolver.class.getDeclaredField("classFactories");
            factoriesField.setAccessible(true);

            // The field is static; obtain the map instance.
            @SuppressWarnings("unchecked")
            Map<Class<?>, ClassFactory> factories = (Map<Class<?>, ClassFactory>) factoriesField.get(null);
            factories.remove(Dummy.class);
        }
    }
}
