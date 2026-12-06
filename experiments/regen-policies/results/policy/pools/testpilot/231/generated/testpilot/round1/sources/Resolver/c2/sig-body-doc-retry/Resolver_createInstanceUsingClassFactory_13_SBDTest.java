package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.Options;          // <-- correct Options class
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Answers;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class Resolver_createInstanceUsingClassFactory_13_SBDTest {

    /** Helper to obtain the private static NO_FACTORY sentinel from Resolver. */
    private static Object getNoFactorySentinel() {
        try {
            Field f = Resolver.class.getDeclaredField("NO_FACTORY");
            f.setAccessible(true);
            return f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        /* -------------------------------------------------
         *  Case 1 – No ClassFactory registered for the class
         * ------------------------------------------------- */
        Options readOptionsNoFactory = mock(Options.class);
        when(readOptionsNoFactory.getClassFactory(String.class)).thenReturn(null);

        // Resolver is abstract – create a mock that calls real methods
        Resolver resolverNoFactory = mock(Resolver.class,
                withSettings()
                        .useConstructor(readOptionsNoFactory)
                        .defaultAnswer(Answers.CALLS_REAL_METHODS));

        JsonObject jsonObj1 = mock(JsonObject.class);

        Object resultNoFactory = resolverNoFactory.createInstanceUsingClassFactory(String.class, jsonObj1);
        assertSame("When no factory is present the sentinel NO_FACTORY must be returned",
                getNoFactorySentinel(), resultNoFactory);

        /* -------------------------------------------------
         *  Case 2 – ClassFactory creates instance and marks it final
         * ------------------------------------------------- */
        Options readOptionsFinal = mock(Options.class);
        ClassFactory factoryFinal = mock(ClassFactory.class);
        when(readOptionsFinal.getClassFactory(Integer.class)).thenReturn(factoryFinal);

        Resolver resolverFinal = mock(Resolver.class,
                withSettings()
                        .useConstructor(readOptionsFinal)
                        .defaultAnswer(Answers.CALLS_REAL_METHODS));

        JsonObject jsonObj2 = mock(JsonObject.class);

        Integer createdInstance = Integer.valueOf(42);
        when(factoryFinal.newInstance(eq(Integer.class), any(JsonObject.class), eq(resolverFinal)))
                .thenReturn(createdInstance);
        when(factoryFinal.isObjectFinal()).thenReturn(true);

        Object finishedSentinel = new Object();
        when(jsonObj2.setFinishedTarget(createdInstance, true)).thenReturn(finishedSentinel);

        Object resultFinal = resolverFinal.createInstanceUsingClassFactory(Integer.class, jsonObj2);
        assertSame("When factory reports object final, setFinishedTarget must be used",
                finishedSentinel, resultFinal);
        verify(jsonObj2, never()).setTarget(any());

        /* -------------------------------------------------
         *  Case 3 – ClassFactory creates instance but does NOT mark it final
         * ------------------------------------------------- */
        Options readOptionsNotFinal = mock(Options.class);
        ClassFactory factoryNotFinal = mock(ClassFactory.class);
        when(readOptionsNotFinal.getClassFactory(Long.class)).thenReturn(factoryNotFinal);

        Resolver resolverNotFinal = mock(Resolver.class,
                withSettings()
                        .useConstructor(readOptionsNotFinal)
                        .defaultAnswer(Answers.CALLS_REAL_METHODS));

        JsonObject jsonObj3 = mock(JsonObject.class);

        Long createdLong = Long.valueOf(123L);
        when(factoryNotFinal.newInstance(eq(Long.class), any(JsonObject.class), eq(resolverNotFinal)))
                .thenReturn(createdLong);
        when(factoryNotFinal.isObjectFinal()).thenReturn(false);

        Object targetSentinel = new Object();
        when(jsonObj3.setTarget(createdLong)).thenReturn(targetSentinel);

        Object resultNotFinal = resolverNotFinal.createInstanceUsingClassFactory(Long.class, jsonObj3);
        assertSame("When factory reports object not final, setTarget must be used",
                targetSentinel, resultNotFinal);
        verify(jsonObj3, never()).setFinishedTarget(any(), anyBoolean());
    }
}
