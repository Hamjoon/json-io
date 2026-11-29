package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Resolver#createInstanceUsingClassFactory(Class, JsonObject)}.
 */
public class Resolver_createInstanceUsingClassFactory_13_SBTest {

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // -------------------------------------------------
        // Arrange – common objects
        // -------------------------------------------------
        Resolver resolver = new Resolver();

        // Resolver has a private field named "readOptions" (type JsonReader.ReadOptions)
        // We replace it with a Mockito mock so we can control its behaviour.
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        JsonReader.ReadOptions mockReadOptions = mock(JsonReader.ReadOptions.class);
        readOptionsField.set(resolver, mockReadOptions);

        // A dummy JsonObject – we will mock its behaviour.
        JsonObject mockJsonObject = mock(JsonObject.class);

        // -------------------------------------------------
        // 1️⃣ No ClassFactory registered → should return Resolver.NO_FACTORY
        // -------------------------------------------------
        when(mockReadOptions.getClassFactory(String.class)).thenReturn(null);
        Object resultNoFactory = resolver.createInstanceUsingClassFactory(String.class, mockJsonObject);
        assertSame("When no ClassFactory is present the method must return NO_FACTORY",
                Resolver.NO_FACTORY, resultNoFactory);
        verify(mockReadOptions, times(1)).getClassFactory(String.class);
        reset(mockReadOptions); // clear interactions for the next scenario

        // -------------------------------------------------
        // 2️⃣ ClassFactory present, isObjectFinal = true
        // -------------------------------------------------
        JsonReader.ClassFactory mockFactoryFinal = mock(JsonReader.ClassFactory.class);
        Object expectedInstance = new Object();               // the object the factory creates
        Object expectedFinished = "FINISHED_RESULT";          // what JsonObject.setFinishedTarget returns

        when(mockReadOptions.getClassFactory(Integer.class)).thenReturn(mockFactoryFinal);
        when(mockFactoryFinal.newInstance(eq(Integer.class), eq(mockJsonObject), eq(resolver)))
                .thenReturn(expectedInstance);
        when(mockFactoryFinal.isObjectFinal()).thenReturn(true);
        when(mockJsonObject.setFinishedTarget(eq(expectedInstance), eq(true)))
                .thenReturn(expectedFinished);

        Object resultFinal = resolver.createInstanceUsingClassFactory(Integer.class, mockJsonObject);
        assertEquals("When factory reports object final, the returned value must be the result of setFinishedTarget",
                expectedFinished, resultFinal);

        verify(mockReadOptions, times(1)).getClassFactory(Integer.class);
        verify(mockFactoryFinal, times(1)).newInstance(eq(Integer.class), eq(mockJsonObject), eq(resolver));
        verify(mockFactoryFinal, times(1)).isObjectFinal();
        verify(mockJsonObject, times(1)).setFinishedTarget(eq(expectedInstance), eq(true));
        reset(mockReadOptions, mockFactoryFinal, mockJsonObject);

        // -------------------------------------------------
        // 3️⃣ ClassFactory present, isObjectFinal = false
        // -------------------------------------------------
        JsonReader.ClassFactory mockFactoryNonFinal = mock(JsonReader.ClassFactory.class);
        Object expectedInstance2 = new Object();               // the object the factory creates
        Object expectedTarget = "TARGET_RESULT";               // what JsonObject.setTarget returns

        when(mockReadOptions.getClassFactory(Double.class)).thenReturn(mockFactoryNonFinal);
        when(mockFactoryNonFinal.newInstance(eq(Double.class), eq(mockJsonObject), eq(resolver)))
                .thenReturn(expectedInstance2);
        when(mockFactoryNonFinal.isObjectFinal()).thenReturn(false);
        when(mockJsonObject.setTarget(eq(expectedInstance2))).thenReturn(expectedTarget);

        Object resultNonFinal = resolver.createInstanceUsingClassFactory(Double.class, mockJsonObject);
        assertEquals("When factory reports object not final, the returned value must be the result of setTarget",
                expectedTarget, resultNonFinal);

        verify(mockReadOptions, times(1)).getClassFactory(Double.class);
        verify(mockFactoryNonFinal, times(1)).newInstance(eq(Double.class), eq(mockJsonObject), eq(resolver));
        verify(mockFactoryNonFinal, times(1)).isObjectFinal();
        verify(mockJsonObject, times(1)).setTarget(eq(expectedInstance2));
    }
}
