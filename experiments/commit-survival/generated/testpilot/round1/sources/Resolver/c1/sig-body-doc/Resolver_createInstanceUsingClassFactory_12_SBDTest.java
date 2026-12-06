package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_createInstanceUsingClassFactory_12_SBDTest {

    // simple POJO used for the test
    public static class Dummy {}

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock the ReadOptions and the ClassFactory behaviours
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        JsonReader.ReadOptions readOptions = mock(JsonReader.ReadOptions.class);
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory factoryFinal = mock(JsonReader.ClassFactory.class);
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory factoryNonFinal = mock(JsonReader.ClassFactory.class);

        // two dummy instances – one for each factory
        Dummy dummyFinal = new Dummy();
        Dummy dummyNonFinal = new Dummy();

        // factory that reports the created object is final
        when(factoryFinal.isObjectFinal()).thenReturn(true);
        when(factoryFinal.newInstance(eq(Dummy.class), any(JsonObject.class), any(Resolver.class)))
                .thenReturn(dummyFinal);

        // factory that reports the created object is NOT final
        when(factoryNonFinal.isObjectFinal()).thenReturn(false);
        when(factoryNonFinal.newInstance(eq(Dummy.class), any(JsonObject.class), any(Resolver.class)))
                .thenReturn(dummyNonFinal);

        // readOptions will return the appropriate factory based on a flag we set later
        // (we will change the stubbed return value between the two calls)
        when(readOptions.getClassFactory(Dummy.class)).thenReturn(factoryFinal, factoryNonFinal);

        // ------------------------------------------------------------
        // Create a Resolver and inject the mocked ReadOptions via reflection
        // ------------------------------------------------------------
        Resolver resolver = new Resolver(); // uses the default constructor
        Field f = Resolver.class.getDeclaredField("readOptions");
        f.setAccessible(true);
        f.set(resolver, readOptions);

        // ------------------------------------------------------------
        // First scenario – factory reports object is final
        // ------------------------------------------------------------
        JsonObject jsonObjFinal = mock(JsonObject.class);
        // setFinishedTarget should return the target object (as the real implementation does)
        when(jsonObjFinal.setFinishedTarget(dummyFinal, true)).thenReturn(dummyFinal);

        Object resultFinal = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObjFinal);

        assertSame("When factory.isObjectFinal() is true the returned object must be the one created by the factory",
                dummyFinal, resultFinal);
        verify(factoryFinal, times(1)).newInstance(eq(Dummy.class), eq(jsonObjFinal), eq(resolver));
        verify(jsonObjFinal, times(1)).setFinishedTarget(dummyFinal, true);
        verify(jsonObjFinal, never()).setTarget(any());

        // ------------------------------------------------------------
        // Second scenario – factory reports object is NOT final
        // ------------------------------------------------------------
        JsonObject jsonObjNonFinal = mock(JsonObject.class);
        // setTarget is void; we just verify it is called
        doNothing().when(jsonObjNonFinal).setTarget(dummyNonFinal);

        Object resultNonFinal = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObjNonFinal);

        assertSame("When factory.isObjectFinal() is false the returned object must still be the one created by the factory",
                dummyNonFinal, resultNonFinal);
        verify(factoryNonFinal, times(1)).newInstance(eq(Dummy.class), eq(jsonObjNonFinal), eq(resolver));
        verify(jsonObjNonFinal, times(1)).setTarget(dummyNonFinal);
        verify(jsonObjNonFinal, never()).setFinishedTarget(any(), anyBoolean());
    }
}
