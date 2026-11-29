package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link Resolver#createInstanceUsingClassFactory(Class, JsonObject)}.
 */
public class Resolver_createInstanceUsingClassFactory_13_SBTest {

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        /* -------------------------------------------------
         * Arrange – create a concrete Resolver (abstract) and
         * replace its private readOptions field with a mock.
         * ------------------------------------------------- */
        // Resolver is abstract – use a mock that calls real methods
        Resolver resolver = mock(Resolver.class, CALLS_REAL_METHODS);

        // Obtain the private field “readOptions” and make it accessible
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        Class<?> readOptionsClass = readOptionsField.getType();   // the actual type (JsonReader.ReadOptions)

        // -----------------------------------------------------------------
        // Create a mock ReadOptions that returns a ClassFactory from a map
        // -----------------------------------------------------------------
        Map<Class<?>, JsonReader.ClassFactory> factoryMap = new HashMap<>();

        Object mockReadOptions = mock(readOptionsClass, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                String method = invocation.getMethod().getName();
                if ("getClassFactory".equals(method) && invocation.getArguments().length == 1) {
                    Class<?> arg = (Class<?>) invocation.getArgument(0);
                    return factoryMap.get(arg);               // may be null → no factory
                }
                // default return for other methods (should not be called)
                return invocation.getMethod().getReturnType().isPrimitive()
                        ? org.mockito.internal.util.MockUtil.DEFAULTS.defaultValue(invocation.getMethod().getReturnType())
                        : null;
            }
        });

        // inject the mock into the resolver
        readOptionsField.set(resolver, mockReadOptions);

        // -----------------------------------------------------------------
        // Obtain the private NO_FACTORY constant via reflection
        // -----------------------------------------------------------------
        Field noFactoryField = Resolver.class.getDeclaredField("NO_FACTORY");
        noFactoryField.setAccessible(true);
        Object NO_FACTORY = noFactoryField.get(null);

        // -----------------------------------------------------------------
        // 1️⃣ No ClassFactory registered → should return Resolver.NO_FACTORY
        // -----------------------------------------------------------------
        // (factoryMap is empty, so getClassFactory will return null)
        JsonObject mockJsonObject = mock(JsonObject.class);
        Object resultNoFactory = resolver.createInstanceUsingClassFactory(String.class, mockJsonObject);
        assertSame("When no ClassFactory is present the method must return NO_FACTORY",
                NO_FACTORY, resultNoFactory);

        // -----------------------------------------------------------------
        // 2️⃣ ClassFactory present, isObjectFinal = true
        // -----------------------------------------------------------------
        JsonReader.ClassFactory mockFactoryFinal = mock(JsonReader.ClassFactory.class);
        Object expectedInstance = new Object();               // object created by the factory
        Object expectedFinished = "FINISHED_RESULT";          // result of JsonObject.setFinishedTarget

        // register the factory for Integer.class
        factoryMap.put(Integer.class, mockFactoryFinal);

        when(mockFactoryFinal.newInstance(eq(Integer.class), eq(mockJsonObject), eq(resolver)))
                .thenReturn(expectedInstance);
        when(mockFactoryFinal.isObjectFinal()).thenReturn(true);
        when(mockJsonObject.setFinishedTarget(eq(expectedInstance), eq(true)))
                .thenReturn(expectedFinished);

        Object resultFinal = resolver.createInstanceUsingClassFactory(Integer.class, mockJsonObject);
        assertEquals("When factory reports object final, the returned value must be the result of setFinishedTarget",
                expectedFinished, resultFinal);

        verify(mockFactoryFinal, times(1)).newInstance(eq(Integer.class), eq(mockJsonObject), eq(resolver));
        verify(mockFactoryFinal, times(1)).isObjectFinal();
        verify(mockJsonObject, times(1)).setFinishedTarget(eq(expectedInstance), eq(true));

        // clean up for next scenario
        factoryMap.clear();
        reset(mockFactoryFinal, mockJsonObject);

        // -----------------------------------------------------------------
        // 3️⃣ ClassFactory present, isObjectFinal = false
        // -----------------------------------------------------------------
        JsonReader.ClassFactory mockFactoryNonFinal = mock(JsonReader.ClassFactory.class);
        Object expectedInstance2 = new Object();               // object created by the factory
        Object expectedTarget = "TARGET_RESULT";               // result of JsonObject.setTarget

        // register the factory for Double.class
        factoryMap.put(Double.class, mockFactoryNonFinal);

        when(mockFactoryNonFinal.newInstance(eq(Double.class), eq(mockJsonObject), eq(resolver)))
                .thenReturn(expectedInstance2);
        when(mockFactoryNonFinal.isObjectFinal()).thenReturn(false);
        when(mockJsonObject.setTarget(eq(expectedInstance2))).thenReturn(expectedTarget);

        Object resultNonFinal = resolver.createInstanceUsingClassFactory(Double.class, mockJsonObject);
        assertEquals("When factory reports object not final, the returned value must be the result of setTarget",
                expectedTarget, resultNonFinal);

        verify(mockFactoryNonFinal, times(1)).newInstance(eq(Double.class), eq(mockJsonObject), eq(resolver));
        verify(mockFactoryNonFinal, times(1)).isObjectFinal();
        verify(mockJsonObject, times(1)).setTarget(eq(expectedInstance2));
    }
}
