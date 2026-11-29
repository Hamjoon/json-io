package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_createInstanceUsingClassFactory_13_SBTest {

    // a simple dummy class used for the Class argument
    public static class Dummy {}

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ------------------------------------------------------------
        // Mocks for the collaborators
        // ------------------------------------------------------------
        JsonReader mockReader = mock(JsonReader.class);
        // Options is an inner class of JsonReader – obtain it via reflection
        Class<?> optionsClass = Class.forName("com.cedarsoftware.io.JsonReader$Options");
        Object mockOptions = mock(optionsClass);
        JsonReader.ClassFactory mockFactory = mock(JsonReader.ClassFactory.class);
        JsonObject mockJsonObj = mock(JsonObject.class);
        Object dummyInstance = new Dummy();

        // ------------------------------------------------------------
        // Build a mock Resolver that calls real methods
        // ------------------------------------------------------------
        Resolver resolver = mock(Resolver.class, CALLS_REAL_METHODS);

        // inject the mocked Options into the private field "readOptions"
        Field optionsField = Resolver.class.getDeclaredField("readOptions");
        optionsField.setAccessible(true);
        optionsField.set(resolver, mockOptions);

        // ------------------------------------------------------------
        // Common stubbing
        // ------------------------------------------------------------
        // stub Options#getClassFactory(...)
        when(((JsonReader.Options) mockOptions).getClassFactory(Dummy.class)).thenReturn(mockFactory);
        // stub the factory to create the dummy instance
        when(mockFactory.newInstance(Dummy.class, mockJsonObj, resolver)).thenReturn(dummyInstance);

        // ------------------------------------------------------------
        // 1) Factory says the object is final -> setFinishedTarget should be used
        // ------------------------------------------------------------
        when(mockFactory.isObjectFinal()).thenReturn(true);
        when(mockJsonObj.setFinishedTarget(dummyInstance, true)).thenReturn("finishedResult");

        Object resultFinal = resolver.createInstanceUsingClassFactory(Dummy.class, mockJsonObj);
        assertEquals("finishedResult", resultFinal);
        verify(mockJsonObj, times(1)).setFinishedTarget(dummyInstance, true);
        verify(mockJsonObj, never()).setTarget(any());

        // ------------------------------------------------------------
        // 2) Factory says the object is NOT final -> setTarget should be used
        // ------------------------------------------------------------
        reset(mockJsonObj);
        when(mockFactory.isObjectFinal()).thenReturn(false);
        when(mockJsonObj.setTarget(dummyInstance)).thenReturn("targetResult");

        Object resultNonFinal = resolver.createInstanceUsingClassFactory(Dummy.class, mockJsonObj);
        assertEquals("targetResult", resultNonFinal);
        verify(mockJsonObj, times(1)).setTarget(dummyInstance);
        verify(mockJsonObj, never()).setFinishedTarget(any(), anyBoolean());
    }
}
