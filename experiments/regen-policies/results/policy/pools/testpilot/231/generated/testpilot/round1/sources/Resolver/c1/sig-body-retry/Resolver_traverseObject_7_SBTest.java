package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Tests for the protected method Resolver.traverseObject(JsonObject).
 * The test covers the three logical paths inside the method:
 *   1. jsonObj.isFinished == true → early return.
 *   2. readWithFactoryIfExists returns a non‑null value → setTarget is called.
 *   3. readWithFactoryIfExists returns null → traverseFields is invoked.
 */
public class Resolver_traverseObject_7_SBTest {

    /**
     * A concrete subclass of Resolver that exposes the protected {@code traverseObject}
     * method as {@code publicTraverse} and allows us to control the behaviour of the
     * two other protected methods that {@code traverseObject} delegates to.
     */
    private static class TestResolver extends Resolver {
        // values that the overridden methods will use / record
        Object factoryResult = null;
        boolean readWithFactoryCalled = false;
        boolean traverseFieldsCalled = false;

        @Override
        protected Object readWithFactoryIfExists(JsonObject jsonObj, Object something) {
            readWithFactoryCalled = true;
            return factoryResult;
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            traverseFieldsCalled = true;
        }

        // Resolver has an abstract method resolveArray; provide a simple stub.
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            // No array handling needed for these tests.
            return null;
        }

        /** expose the protected method for the test */
        public void publicTraverse(JsonObject jsonObj) {
            super.traverseObject(jsonObj);
        }

        /** reset the call‑recording flags */
        public void resetFlags() {
            readWithFactoryCalled = false;
            traverseFieldsCalled = false;
        }
    }

    @Test
    public void testTraverseObject() throws Exception {
        // --------------------------------------------------------------
        // 1. jsonObj.isFinished == true → method returns immediately
        // --------------------------------------------------------------
        JsonObject finishedObj = Mockito.mock(JsonObject.class);
        // set the public field 'isFinished' on the mock instance via reflection
        Field finishedField = JsonObject.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(finishedObj, true);

        TestResolver resolver = new TestResolver();
        resolver.publicTraverse(finishedObj);

        // No internal methods should have been invoked
        assertFalse("readWithFactoryIfExists must not be called when isFinished is true",
                resolver.readWithFactoryCalled);
        assertFalse("traverseFields must not be called when isFinished is true",
                resolver.traverseFieldsCalled);
        // setTarget should never be called on the mock
        Mockito.verify(finishedObj, Mockito.never()).setTarget(Mockito.any());

        // --------------------------------------------------------------
        // 2. isFinished == false and factory returns a non‑null object
        // --------------------------------------------------------------
        JsonObject objWithFactory = Mockito.mock(JsonObject.class);
        Field notFinishedField = JsonObject.class.getDeclaredField("isFinished");
        notFinishedField.setAccessible(true);
        notFinishedField.setBoolean(objWithFactory, false);

        Object special = new Object();
        resolver.resetFlags();
        resolver.factoryResult = special; // make factory return a non‑null value

        resolver.publicTraverse(objWithFactory);

        // readWithFactoryIfExists must have been called
        assertTrue("readWithFactoryIfExists should be called when not finished", resolver.readWithFactoryCalled);
        // traverseFields must NOT be called because we got a special object
        assertFalse("traverseFields must not be called when factory supplies a value", resolver.traverseFieldsCalled);
        // setTarget must be called with the special object
        Mockito.verify(objWithFactory, Mockito.times(1)).setTarget(special);

        // --------------------------------------------------------------
        // 3. isFinished == false and factory returns null → traverseFields is used
        // --------------------------------------------------------------
        JsonObject objWithoutFactory = Mockito.mock(JsonObject.class);
        Field notFinishedField2 = JsonObject.class.getDeclaredField("isFinished");
        notFinishedField2.setAccessible(true);
        notFinishedField2.setBoolean(objWithoutFactory, false);

        resolver.resetFlags();
        resolver.factoryResult = null; // factory returns null

        resolver.publicTraverse(objWithoutFactory);

        // readWithFactoryIfExists must have been called
        assertTrue("readWithFactoryIfExists should be called when not finished", resolver.readWithFactoryCalled);
        // traverseFields must be called because factory returned null
        assertTrue("traverseFields should be called when factory returns null", resolver.traverseFieldsCalled);
        // setTarget must NOT be called
        Mockito.verify(objWithoutFactory, Mockito.never()).setTarget(Mockito.any());
    }
}
