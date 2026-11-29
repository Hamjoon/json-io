package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_createInstanceUsingClassFactory_13_SBTest {

    // a dummy class used for the Class argument
    private static class Dummy {}

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ------------------------------------------------------------
        // Prepare a Resolver instance (concrete subclass) and inject a mocked ReadOptions
        // ------------------------------------------------------------
        Resolver resolver = new Resolver() { /* no abstract methods to implement */ };

        // Obtain the (package‑private) ReadOptions class via reflection
        Class<?> readOptionsClass = Class.forName("com.cedarsoftware.io.JsonReader$ReadOptions");
        Object mockReadOptions = Mockito.mock(readOptionsClass);

        // The Resolver class holds a private field named "readOptions"
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(resolver, mockReadOptions);

        // ------------------------------------------------------------
        // Mock JsonObject – we will verify the interactions with it
        // ------------------------------------------------------------
        JsonObject mockJsonObject = Mockito.mock(JsonObject.class);

        // ------------------------------------------------------------
        // 1) No ClassFactory registered – should return Resolver.NO_FACTORY
        // ------------------------------------------------------------
        // mockReadOptions.getClassFactory(Dummy.class) -> null
        Method getClassFactory = readOptionsClass.getMethod("getClassFactory", Class.class);
        Mockito.when(getClassFactory.invoke(mockReadOptions, Dummy.class)).thenReturn(null);

        Method method = Resolver.class.getDeclaredMethod(
                "createInstanceUsingClassFactory", Class.class, JsonObject.class);
        method.setAccessible(true);
        Object resultNoFactory = method.invoke(resolver, Dummy.class, mockJsonObject);

        // Resolver.NO_FACTORY is a package‑private static final field
        Field noFactoryField = Resolver.class.getDeclaredField("NO_FACTORY");
        noFactoryField.setAccessible(true);
        Object expectedNoFactory = noFactoryField.get(null);
        assertSame("When no ClassFactory is present the method must return NO_FACTORY",
                expectedNoFactory, resultNoFactory);

        // ------------------------------------------------------------
        // 2) ClassFactory present, isObjectFinal() == true
        // ------------------------------------------------------------
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);
        Object createdInstance = new Dummy(); // any object is fine
        Object finishedResult = new Object(); // what setFinishedTarget will return

        // configure mockReadOptions to return mockFactory
        Mockito.when(getClassFactory.invoke(mockReadOptions, Dummy.class)).thenReturn(mockFactory);
        Mockito.when(mockFactory.newInstance(Dummy.class, mockJsonObject, resolver)).thenReturn(createdInstance);
        Mockito.when(mockFactory.isObjectFinal()).thenReturn(true);
        Mockito.when(mockJsonObject.setFinishedTarget(createdInstance, true)).thenReturn(finishedResult);

        Object resultFinal = method.invoke(resolver, Dummy.class, mockJsonObject);
        assertSame("When factory reports object final the JsonObject.setFinishedTarget result must be returned",
                finishedResult, resultFinal);
        Mockito.verify(mockJsonObject, Mockito.times(1)).setFinishedTarget(createdInstance, true);
        Mockito.verify(mockJsonObject, Mockito.never()).setTarget(Mockito.any());

        // ------------------------------------------------------------
        // 3) ClassFactory present, isObjectFinal() == false
        // ------------------------------------------------------------
        // reset the JsonObject mock to avoid cross‑test call counting
        Mockito.reset(mockJsonObject);

        JsonReader.ClassFactory mockFactory2 = Mockito.mock(JsonReader.ClassFactory.class);
        Object createdInstance2 = new Dummy();
        Object targetResult = new Object(); // what setTarget will return

        // re‑configure mockReadOptions to return the second factory
        Mockito.when(getClassFactory.invoke(mockReadOptions, Dummy.class)).thenReturn(mockFactory2);
        Mockito.when(mockFactory2.newInstance(Dummy.class, mockJsonObject, resolver)).thenReturn(createdInstance2);
        Mockito.when(mockFactory2.isObjectFinal()).thenReturn(false);
        Mockito.when(mockJsonObject.setTarget(createdInstance2)).thenReturn(targetResult);

        Object resultNonFinal = method.invoke(resolver, Dummy.class, mockJsonObject);
        assertSame("When factory reports object not final the JsonObject.setTarget result must be returned",
                targetResult, resultNonFinal);
        Mockito.verify(mockJsonObject, Mockito.times(1)).setTarget(createdInstance2);
        // No call to setFinishedTarget should happen in this branch
        Mockito.verify(mockJsonObject, Mockito.never()).setFinishedTarget(Mockito.any(), Mockito.anyBoolean());
    }
}
