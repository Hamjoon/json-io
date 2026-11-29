package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_createInstanceUsingClassFactory_12_SBTest {

    // a simple class used for the test
    public static class Dummy {}

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ----- arrange -------------------------------------------------------
        // the object that the factory will create
        Dummy expectedInstance = new Dummy();

        // mock JsonReader.ClassFactory
        JsonReader.ClassFactory classFactory = mock(JsonReader.ClassFactory.class);
        when(classFactory.newInstance(Dummy.class, any(JsonObject.class), any(Resolver.class)))
                .thenReturn(expectedInstance);
        // we want the factory to say the object is NOT final, so Resolver will call jsonObj.setTarget()
        when(classFactory.isObjectFinal()).thenReturn(false);

        // mock JsonReader.ReadOptions – this is the type held inside Resolver
        JsonReader.ReadOptions readOptions = mock(JsonReader.ReadOptions.class);
        when(readOptions.getClassFactory(Dummy.class)).thenReturn(classFactory);

        // create a real Resolver and inject the mocked ReadOptions via reflection
        Resolver resolver = new Resolver();
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(resolver, readOptions);

        // spy a JsonObject so we can verify interactions
        JsonObject jsonObj = spy(new JsonObject());

        // ----- act -----------------------------------------------------------
        Object result = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObj);

        // ----- assert ---------------------------------------------------------
        // the method should return the instance produced by the factory
        assertSame("Returned instance should be the one created by the factory", expectedInstance, result);

        // because isObjectFinal() returned false, Resolver must call jsonObj.setTarget(...)
        verify(jsonObj, times(1)).setTarget(expectedInstance);
        // and must NOT call setFinishedTarget(...)
        verify(jsonObj, never()).setFinishedTarget(any(), anyBoolean());
    }
}
