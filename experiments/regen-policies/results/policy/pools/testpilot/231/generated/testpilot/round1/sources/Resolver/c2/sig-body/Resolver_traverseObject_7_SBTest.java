package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for the protected Resolver.traverseObject(JsonObject) method.
 * The test covers three scenarios in a single @Test method:
 *   1. jsonObj.isFinished == true → method returns immediately.
 *   2. jsonObj.isFinished == false and readWithFactoryIfExists returns a non‑null object
 *      → setTarget is called and traverseFields is NOT called.
 *   3. jsonObj.isFinished == false and readWithFactoryIfExists returns null
 *      → traverseFields IS called.
 */
public class Resolver_traverseObject_7_SBTest {

    @Test
    public void testTraverseObject() throws Exception {
        // --------------------------------------------------------------------
        // 1) jsonObj.isFinished == true → early return, no other calls.
        // --------------------------------------------------------------------
        TestResolver resolver = new TestResolver();

        JsonObject finishedObj = new JsonObject();
        setFinishedFlag(finishedObj, true);

        resolver.callTraverse(finishedObj);
        assertFalse("readWithFactoryIfExists must NOT be called when isFinished is true",
                resolver.readCalled);
        assertFalse("traverseFields must NOT be called when isFinished is true",
                resolver.traverseCalled);

        // --------------------------------------------------------------------
        // 2) isFinished == false, factory returns a non‑null object → setTarget called.
        // --------------------------------------------------------------------
        resolver.reset();
        JsonObject notFinishedObj = new JsonObject();
        setFinishedFlag(notFinishedObj, false);
        resolver.factoryResult = "factoryResult";

        JsonObject spyObj = Mockito.spy(notFinishedObj);
        resolver.callTraverse(spyObj);

        assertTrue("readWithFactoryIfExists must be called when isFinished is false",
                resolver.readCalled);
        assertFalse("traverseFields must NOT be called when factory returns a value",
                resolver.traverseCalled);
        Mockito.verify(spyObj).setTarget("factoryResult");

        // --------------------------------------------------------------------
        // 3) isFinished == false, factory returns null → traverseFields called.
        // --------------------------------------------------------------------
        resolver.reset();
        JsonObject noFactoryObj = new JsonObject();
        setFinishedFlag(noFactoryObj, false);
        resolver.factoryResult = null; // explicit for clarity

        resolver.callTraverse(noFactoryObj);

        assertTrue("readWithFactoryIfExists must be called when isFinished is false",
                resolver.readCalled);
        assertTrue("traverseFields must be called when factory returns null",
                resolver.traverseCalled);
    }

    /**
     * Utility to set the package‑private {@code isFinished} field of JsonObject.
     */
    private static void setFinishedFlag(JsonObject obj, boolean value) throws Exception {
        java.lang.reflect.Field f = JsonObject.class.getDeclaredField("isFinished");
        f.setAccessible(true);
        f.setBoolean(obj, value);
    }

    /**
     * A concrete Resolver that exposes the protected {@code traverseObject} method
     * and allows us to control/observe the behaviour of the two protected helper
     * methods {@code readWithFactoryIfExists} and {@code traverseFields}.
     */
    static class TestResolver extends Resolver {
        boolean readCalled = false;
        boolean traverseCalled = false;
        Object factoryResult = null; // value to be returned by readWithFactoryIfExists

        void reset() {
            readCalled = false;
            traverseCalled = false;
            factoryResult = null;
        }

        @Override
        protected Object readWithFactoryIfExists(JsonObject jsonObj, Object something) {
            readCalled = true;
            return factoryResult;
        }

        @Override
        protected void traverseFields(JsonObject jsonObj) {
            traverseCalled = true;
        }

        /** Exposes the protected method for testing. */
        public void callTraverse(JsonObject jsonObj) {
            super.traverseObject(jsonObj);
        }
    }
}
