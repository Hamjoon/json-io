package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@code Resolver#createInstanceUsingClassFactory(Class, JsonObject)} method.
 */
public class Resolver_createInstanceUsingClassFactory_12_SBDTest {

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a Resolver (mocked abstract class) and inject a mocked Options
        // ------------------------------------------------------------
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        JsonReader.Options mockReadOptions = Mockito.mock(JsonReader.Options.class);
        java.lang.reflect.Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(resolver, mockReadOptions);

        // ------------------------------------------------------------
        // Arrange – a simple class to be instantiated by the factory
        // ------------------------------------------------------------
        class MyClass { }

        // ------------------------------------------------------------
        // Arrange – mock the ClassFactory that the Resolver will use
        // ------------------------------------------------------------
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);
        Mockito.when(mockReadOptions.getClassFactory(MyClass.class)).thenReturn(mockFactory);

        MyClass createdInstance = new MyClass();

        // ------------------------------------------------------------
        // Scenario 1: the factory reports the object is final
        // ------------------------------------------------------------
        Mockito.when(mockFactory.isObjectFinal()).thenReturn(true);
        Mockito.when(mockFactory.newInstance(
                Mockito.eq(MyClass.class),
                Mockito.any(JsonObject.class),
                Mockito.eq(resolver)))
                .thenReturn(createdInstance);

        JsonObject jsonObjFinished = Mockito.mock(JsonObject.class);
        // setFinishedTarget returns void – no stubbing needed

        Object resultFinished = resolver.createInstanceUsingClassFactory(MyClass.class, jsonObjFinished);
        assertSame("When the factory marks the object as final, the returned value should be the finished target.",
                createdInstance, resultFinished);
        Mockito.verify(jsonObjFinished).setFinishedTarget(createdInstance, true);
        Mockito.verify(jsonObjFinished, Mockito.never()).setTarget(Mockito.any());

        // ------------------------------------------------------------
        // Scenario 2: the factory reports the object is NOT final
        // ------------------------------------------------------------
        Mockito.when(mockFactory.isObjectFinal()).thenReturn(false);

        JsonObject jsonObjTarget = Mockito.mock(JsonObject.class);
        // setTarget returns void – no stubbing needed

        Object resultTarget = resolver.createInstanceUsingClassFactory(MyClass.class, jsonObjTarget);
        assertSame("When the factory does not mark the object as final, the returned value should be the target.",
                createdInstance, resultTarget);
        Mockito.verify(jsonObjTarget).setTarget(createdInstance);
        Mockito.verify(jsonObjTarget, Mockito.never())
                .setFinishedTarget(Mockito.any(), Mockito.anyBoolean());
    }
}
