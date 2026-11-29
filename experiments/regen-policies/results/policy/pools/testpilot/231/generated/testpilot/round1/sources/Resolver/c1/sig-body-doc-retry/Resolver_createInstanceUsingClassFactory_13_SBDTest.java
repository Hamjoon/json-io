package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_createInstanceUsingClassFactory_13_SBDTest {

    // a simple dummy class used for the test
    public static class Dummy {}

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------

        // mock the ClassFactory that will be returned from ReadOptions
        JsonReader.ClassFactory classFactory = Mockito.mock(JsonReader.ClassFactory.class);
        // the factory will claim that the created object is final
        Mockito.when(classFactory.isObjectFinal()).thenReturn(true);
        // the object that the factory creates
        Object createdInstance = new Object();
        // when newInstance is called, return the createdInstance
        Mockito.when(classFactory.newInstance(Mockito.eq(Dummy.class),
                                              Mockito.any(JsonObject.class),
                                              Mockito.any(Resolver.class)))
               .thenReturn(createdInstance);

        // mock JsonObject that will receive the created instance
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        // when setFinishedTarget is called, return a sentinel value
        String finishedResult = "finished-target";
        Mockito.when(jsonObject.setFinishedTarget(createdInstance, true))
               .thenReturn(finishedResult);

        // mock ReadOptions to return our classFactory for Dummy.class
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(readOptions.getClassFactory(Dummy.class)).thenReturn(classFactory);

        // create a Resolver instance (mocked, but with real method calls)
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        // inject the mocked ReadOptions via reflection
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(resolver, readOptions);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        Object result = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObject);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // the result should be the value returned from setFinishedTarget
        assertEquals(finishedResult, result);

        // verify that the factory was asked to create the instance
        Mockito.verify(classFactory).newInstance(Dummy.class, jsonObject, resolver);
        // verify that setFinishedTarget was called with the created instance and true
        Mockito.verify(jsonObject).setFinishedTarget(createdInstance, true);
        // verify that setTarget was NOT called because the object is final
        Mockito.verify(jsonObject, Mockito.never()).setTarget(Mockito.any());
    }
}
