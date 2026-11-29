package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_createInstanceUsingClassFactory_12_SBTest {

    // a simple dummy class used for the Class argument
    public static class Dummy {}

    /**
     * Concrete subclass of {@link Resolver} that provides a no‑op implementation of the
     * abstract {@code resolve} method.  This allows us to instantiate a Resolver instance
     * for testing the {@code createInstanceUsingClassFactory} method.
     */
    private static class TestResolver extends Resolver {
        public TestResolver(JsonReader readOptions) {
            super(readOptions);
        }

        @Override
        public Object resolve(JsonObject jsonObject) {
            // not used in this test
            return null;
        }
    }

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mocks for JsonReader.Options, its ClassFactory and JsonObject
        // ------------------------------------------------------------
        JsonReader.Options readOptions = Mockito.mock(JsonReader.Options.class);
        JsonReader.ClassFactory classFactory = Mockito.mock(JsonReader.ClassFactory.class);
        JsonObject jsonObject = Mockito.mock(JsonObject.class);

        // Resolver instance – use the concrete TestResolver and inject the mocked Options
        Resolver resolver = new TestResolver(null);
        Field readOptionsField = Resolver.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(resolver, readOptions);

        // Stub Options to return our mocked ClassFactory for any class
        Mockito.when(readOptions.getClassFactory(Mockito.any(Class.class))).thenReturn(classFactory);

        // ------------------------------------------------------------
        // Scenario 1 – classFactory.isObjectFinal() == false
        // ------------------------------------------------------------
        Object target1 = new Object();
        Mockito.when(classFactory.isObjectFinal()).thenReturn(false);
        Mockito.when(classFactory.newInstance(Mockito.eq(Dummy.class), Mockito.eq(jsonObject), Mockito.eq(resolver)))
               .thenReturn(target1);

        Object result1 = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObject);

        // Verify that the returned object is the one produced by the factory
        assertSame("Returned instance should be the factory‑created target", target1, result1);
        // Verify that JsonObject.setTarget was called with the target
        Mockito.verify(jsonObject, Mockito.times(1)).setTarget(target1);
        // No call to setFinishedTarget in this branch
        Mockito.verify(jsonObject, Mockito.never()).setFinishedTarget(Mockito.any(), Mockito.anyBoolean());

        // ------------------------------------------------------------
        // Scenario 2 – classFactory.isObjectFinal() == true
        // ------------------------------------------------------------
        // Reset interactions on jsonObject for a clean verification
        Mockito.reset(jsonObject);
        Object target2 = new Object();
        String finishedMarker = "FINISHED";
        Mockito.when(classFactory.isObjectFinal()).thenReturn(true);
        Mockito.when(classFactory.newInstance(Mockito.eq(Dummy.class), Mockito.eq(jsonObject), Mockito.eq(resolver)))
               .thenReturn(target2);
        Mockito.when(jsonObject.setFinishedTarget(target2, true)).thenReturn(finishedMarker);

        Object result2 = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObject);

        // The method should return whatever setFinishedTarget returns
        assertEquals("When factory marks object final, result should be setFinishedTarget's return value",
                     finishedMarker, result2);
        // Verify that setFinishedTarget was called with the correct arguments
        Mockito.verify(jsonObject, Mockito.times(1)).setFinishedTarget(target2, true);
        // setTarget must not be called in this branch
        Mockito.verify(jsonObject, Mockito.never()).setTarget(Mockito.any());

        // ------------------------------------------------------------
        // Scenario 3 – no ClassFactory registered (readOptions returns null)
        // ------------------------------------------------------------
        Mockito.when(readOptions.getClassFactory(Mockito.any(Class.class))).thenReturn(null);
        Object result3 = resolver.createInstanceUsingClassFactory(Dummy.class, jsonObject);

        // The implementation returns Resolver.NO_FACTORY when no factory is found.
        // NO_FACTORY is a package‑private static field; we can compare by reference.
        Field noFactoryField = Resolver.class.getDeclaredField("NO_FACTORY");
        noFactoryField.setAccessible(true);
        Object noFactory = noFactoryField.get(null);
        assertSame("When no factory is present, the sentinel NO_FACTORY should be returned",
                   noFactory, result3);
    }
}
