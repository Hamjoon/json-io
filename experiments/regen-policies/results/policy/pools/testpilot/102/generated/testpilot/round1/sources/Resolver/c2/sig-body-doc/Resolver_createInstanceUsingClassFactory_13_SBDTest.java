package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_createInstanceUsingClassFactory_13_SBDTest {

    // a simple dummy class used for the factory lookup
    public static class Dummy {}

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock the JsonReader, its ClassFactory and a JsonObject
        // ------------------------------------------------------------
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);
        JsonObject mockJson = Mockito.mock(JsonObject.class);

        // The class we are going to request a factory for
        Class<Dummy> clazz = Dummy.class;

        // Tell the reader to return our mock factory for Dummy.class
        Mockito.when(mockReader.getClassFactory(clazz)).thenReturn(mockFactory);

        // ------------------------------------------------------------
        // First sub‑test: factory reports the object is final
        // ------------------------------------------------------------
        Object createdInstance = new Dummy();                     // the object the factory creates
        Object finalResult = "finalResult";                       // what setFinishedTarget will return

        Mockito.when(mockFactory.isObjectFinal()).thenReturn(true);
        Mockito.when(mockFactory.newInstance(clazz, mockJson, Mockito.any(Resolver.class)))
               .thenReturn(createdInstance);
        Mockito.when(mockJson.setFinishedTarget(createdInstance, true))
               .thenReturn(finalResult);

        // Build a Resolver and inject the mocked JsonReader via reflection
        Resolver resolver = new Resolver();                       // assume a no‑arg ctor exists
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(resolver, mockReader);

        // Invoke the method under test
        Object resultFinal = resolver.createInstanceUsingClassFactory(clazz, mockJson);

        // Verify behaviour for the “final” path
        assertSame("When factory is final the result must be the value from setFinishedTarget",
                finalResult, resultFinal);
        Mockito.verify(mockFactory).newInstance(clazz, mockJson, resolver);
        Mockito.verify(mockJson).setFinishedTarget(createdInstance, true);
        Mockito.verify(mockJson, Mockito.never()).setTarget(Mockito.any());

        // ------------------------------------------------------------
        // Second sub‑test: factory reports the object is NOT final
        // ------------------------------------------------------------
        Object nonFinalResult = "nonFinalResult";

        // Re‑configure the mock for the non‑final scenario
        Mockito.reset(mockFactory, mockJson);
        Mockito.when(mockReader.getClassFactory(clazz)).thenReturn(mockFactory);
        Mockito.when(mockFactory.isObjectFinal()).thenReturn(false);
        Mockito.when(mockFactory.newInstance(clazz, mockJson, resolver))
               .thenReturn(createdInstance);
        Mockito.when(mockJson.setTarget(createdInstance)).thenReturn(nonFinalResult);

        // Call the method again
        Object resultNonFinal = resolver.createInstanceUsingClassFactory(clazz, mockJson);

        // Verify behaviour for the “non‑final” path
        assertSame("When factory is not final the result must be the value from setTarget",
                nonFinalResult, resultNonFinal);
        Mockito.verify(mockFactory).newInstance(clazz, mockJson, resolver);
        Mockito.verify(mockJson).setTarget(createdInstance);
        Mockito.verify(mockJson, Mockito.never()).setFinishedTarget(Mockito.any(), Mockito.anyBoolean());
    }
}
