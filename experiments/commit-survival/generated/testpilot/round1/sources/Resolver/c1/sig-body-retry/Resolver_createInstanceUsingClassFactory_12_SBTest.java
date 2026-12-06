package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.Answers;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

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
        when(classFactory.newInstance(eq(Dummy.class), any(JsonObject.class), any(Resolver.class)))
                .thenReturn(expectedInstance);
        // we want the factory to say the object is NOT final, so Resolver will call jsonObj.setTarget()
        when(classFactory.isObjectFinal()).thenReturn(false);

        // --------------------------------------------------------------
        // The Resolver class holds a field named "readOptions". Its type
        // varies between library versions (e.g., JsonReader.ReadOptions,
        // JsonReader.Options, etc.).  To stay version‑agnostic we obtain the
        // field type via reflection and mock that exact type.
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        Class<?> readOptionsClass = readOptionsField.getType();

        // mock the concrete read‑options class
        Object readOptionsMock = mock(readOptionsClass, Answers.RETURNS_DEEP_STUBS);
        // configure readOptionsMock.getClassFactory(Dummy.class) → classFactory
        Method getClassFactoryMethod = readOptionsClass.getMethod("getClassFactory", Class.class);
        when(getClassFactoryMethod.invoke(readOptionsMock, Dummy.class)).thenReturn(classFactory);

        // create a Resolver instance that calls real methods (Resolver is abstract)
        Resolver resolver = mock(Resolver.class, Answers.CALLS_REAL_METHODS);
        // inject the mocked readOptions into the resolver
        readOptionsField.set(resolver, readOptionsMock);

        // spy a JsonObject so we can verify interactions
        JsonObject jsonObj = spy(new JsonObject());

        // ----- act -----------------------------------------------------------
        Object result = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObj);

        // ----- assert ---------------------------------------------------------
        // the method should return the instance produced by the factory
        assertSame("Returned instance should be the one created by the factory",
                expectedInstance, result);

        // because isObjectFinal() returned false, Resolver must call jsonObj.setTarget(...)
        verify(jsonObj, times(1)).setTarget(expectedInstance);
        // and must NOT call setFinishedTarget(...)
        verify(jsonObj, never()).setFinishedTarget(any(), anyBoolean());
    }
}
