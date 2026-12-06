package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#createInstanceUsingClassFactory(Class, JsonObject)}.
 */
public class Resolver_createInstanceUsingClassFactory_13_SDTest {

    // simple POJO used for the test
    public static class Dummy {
        public String value = "dummy";
    }

    @Test
    public void testCreateInstanceUsingClassFactory() {
        // --------------------------------------------------------------------
        // Arrange – mock a ClassFactory that creates a Dummy instance and
        // reports that the object is final (i.e. fully loaded).
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ClassFactory<Dummy> factory = (ClassFactory<Dummy>) Mockito.mock(ClassFactory.class);
        JsonObject json = new JsonObject();               // the JsonObject that will be passed to the resolver
        Dummy created = new Dummy();

        Mockito.when(factory.newInstance(Dummy.class, json)).thenReturn(created);
        Mockito.when(factory.isObjectFinal()).thenReturn(true);

        // --------------------------------------------------------------------
        // Mock the static registry that Resolver uses to look‑up a ClassFactory.
        // --------------------------------------------------------------------
        try (MockedStatic<ClassFactoryRegistry> mockedRegistry = Mockito.mockStatic(ClassFactoryRegistry.class)) {
            mockedRegistry.when(() -> ClassFactoryRegistry.getFactory(Dummy.class)).thenReturn(factory);

            // ----------------------------------------------------------------
            // Act – invoke the method under test.
            // ----------------------------------------------------------------
            Resolver resolver = new Resolver();
            Object result = resolver.createInstanceUsingClassFactory(Dummy.class, json);

            // ----------------------------------------------------------------
            // Assert – the factory should have been used, the returned object
            // must be the one supplied by the factory and the JsonObject must
            // be marked as finished because the factory reports a final object.
            // ----------------------------------------------------------------
            assertSame("Resolver should return the instance supplied by the factory", created, result);
            assertTrue("JsonObject should be marked finished when factory.isObjectFinal() is true", json.isFinished());
        }

        // --------------------------------------------------------------------
        // Now repeat the test with a non‑final factory – the JsonObject must
        // stay unfinished.
        // --------------------------------------------------------------------
        JsonObject json2 = new JsonObject();
        @SuppressWarnings("unchecked")
        ClassFactory<Dummy> nonFinalFactory = (ClassFactory<Dummy>) Mockito.mock(ClassFactory.class);
        Mockito.when(nonFinalFactory.newInstance(Dummy.class, json2)).thenReturn(created);
        Mockito.when(nonFinalFactory.isObjectFinal()).thenReturn(false);

        try (MockedStatic<ClassFactoryRegistry> mockedRegistry = Mockito.mockStatic(ClassFactoryRegistry.class)) {
            mockedRegistry.when(() -> ClassFactoryRegistry.getFactory(Dummy.class)).thenReturn(nonFinalFactory);

            Resolver resolver = new Resolver();
            Object result2 = resolver.createInstanceUsingClassFactory(Dummy.class, json2);

            assertSame("Resolver should still return the instance supplied by the factory", created, result2);
            assertFalse("JsonObject must NOT be marked finished when factory.isObjectFinal() is false",
                    json2.isFinished());
        }
    }
}
