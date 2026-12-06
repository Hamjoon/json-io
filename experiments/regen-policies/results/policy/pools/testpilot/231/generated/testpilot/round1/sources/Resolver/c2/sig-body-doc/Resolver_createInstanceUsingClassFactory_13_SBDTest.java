package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_createInstanceUsingClassFactory_13_SBDTest {

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        /* -------------------------------------------------
         *  Case 1 – No ClassFactory registered for the class
         * ------------------------------------------------- */
        JsonReader.ReadOptions readOptionsNoFactory = mock(JsonReader.ReadOptions.class);
        when(readOptionsNoFactory.getClassFactory(String.class)).thenReturn(null);
        Resolver resolverNoFactory = new Resolver(readOptionsNoFactory);
        JsonObject jsonObj1 = mock(JsonObject.class);

        Object resultNoFactory = resolverNoFactory.createInstanceUsingClassFactory(String.class, jsonObj1);
        assertSame("When no factory is present the sentinel NO_FACTORY must be returned",
                Resolver.NO_FACTORY, resultNoFactory);

        /* -------------------------------------------------
         *  Case 2 – ClassFactory creates instance and marks it final
         * ------------------------------------------------- */
        JsonReader.ReadOptions readOptionsFinal = mock(JsonReader.ReadOptions.class);
        ClassFactory factoryFinal = mock(ClassFactory.class);
        when(readOptionsFinal.getClassFactory(Integer.class)).thenReturn(factoryFinal);
        Resolver resolverFinal = new Resolver(readOptionsFinal);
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
        JsonReader.ReadOptions readOptionsNotFinal = mock(JsonReader.ReadOptions.class);
        ClassFactory factoryNotFinal = mock(ClassFactory.class);
        when(readOptionsNotFinal.getClassFactory(Long.class)).thenReturn(factoryNotFinal);
        Resolver resolverNotFinal = new Resolver(readOptionsNotFinal);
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
