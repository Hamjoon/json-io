package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code Resolver.traverseObject(JsonObject)} method.
 * The test covers the three logical branches:
 * <ul>
 *   <li>the {@code JsonObject} is already finished – the method returns immediately;</li>
 *   <li>the factory creates a special object – the special object is set as the target;</li>
 *   <li>no special object is created – the fields are traversed.</li>
 * </ul>
 */
public class Resolver_traverseObject_7_SBTest {

    /**
     * Helper subclass that makes {@code traverseObject} public and allows us to
     * control the behaviour of the two protected hooks {@code readWithFactoryIfExists}
     * and {@code traverseFields}.
     */
    private static class TestResolver extends Resolver {
        // values that the overridden hooks will return / record
        Object factoryResult = null;
        JsonObject receivedJsonForFactory = null;
        JsonObject receivedJsonForTraverse = null;
        boolean traverseFieldsCalled = false;

        @Override
        protected Object readWithFactoryIfExists(JsonObject jsonObj, Object ignored) {
            receivedJsonForFactory = jsonObj;
            return factoryResult;
        }

        // make the visibility at least as wide as the method in Resolver
        @Override
        public void traverseFields(JsonObject jsonObj) {
            traverseFieldsCalled = true;
            receivedJsonForTraverse = jsonObj;
        }

        /** expose the protected method for the test */
        public void publicTraverse(JsonObject jsonObj) {
            super.traverseObject(jsonObj);
        }

        // -----------------------------------------------------------------
        // Stub implementations for the abstract methods of Resolver
        // -----------------------------------------------------------------
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            // Not needed for this test – return null
            return null;
        }

        @Override
        protected Object resolveObject(Type type, Map<String, Object> map) {
            // Not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testTraverseObject() throws Exception {
        // -----------------------------------------------------------------
        // 1. jsonObj.isFinished == true  →  early return, nothing else happens
        // -----------------------------------------------------------------
        TestResolver resolver1 = new TestResolver();

        JsonObject finishedObj = (JsonObject) Class.forName("com.cedarsoftware.io.JsonObject")
                .getDeclaredConstructor()
                .newInstance();

        // set the package‑private field isFinished to true
        Field finishedFlag = finishedObj.getClass().getDeclaredField("isFinished");
        finishedFlag.setAccessible(true);
        finishedFlag.setBoolean(finishedObj, true);

        resolver1.publicTraverse(finishedObj);

        assertNull("Factory should not be consulted when object is finished", resolver1.receivedJsonForFactory);
        assertFalse("traverseFields must not be called when object is finished", resolver1.traverseFieldsCalled);

        // -----------------------------------------------------------------
        // 2. jsonObj.isFinished == false, factory returns a special object
        // -----------------------------------------------------------------
        TestResolver resolver2 = new TestResolver();
        resolver2.factoryResult = new String("SPECIAL");

        JsonObject objWithFactory = (JsonObject) Class.forName("com.cedarsoftware.io.JsonObject")
                .getDeclaredConstructor()
                .newInstance();

        // ensure isFinished == false
        Field flag2 = objWithFactory.getClass().getDeclaredField("isFinished");
        flag2.setAccessible(true);
        flag2.setBoolean(objWithFactory, false);

        // spy on the JsonObject to verify setTarget(..) is invoked
        JsonObject spyObj = Mockito.spy(objWithFactory);
        resolver2.publicTraverse(spyObj);

        // verify that the factory was consulted with the same JsonObject instance
        assertSame("Factory should receive the same JsonObject", spyObj, resolver2.receivedJsonForFactory);
        // verify that setTarget was called with the special object
        verify(spyObj, times(1)).setTarget("SPECIAL");
        // traverseFields must not be called because a special object was produced
        assertFalse("traverseFields must not be called when factory returns a value", resolver2.traverseFieldsCalled);

        // -----------------------------------------------------------------
        // 3. jsonObj.isFinished == false, factory returns null → traverseFields
        // -----------------------------------------------------------------
        TestResolver resolver3 = new TestResolver(); // factoryResult stays null

        JsonObject objNoFactory = (JsonObject) Class.forName("com.cedarsoftware.io.JsonObject")
                .getDeclaredConstructor()
                .newInstance();

        // ensure isFinished == false
        Field flag3 = objNoFactory.getClass().getDeclaredField("isFinished");
        flag3.setAccessible(true);
        flag3.setBoolean(objNoFactory, false);

        resolver3.publicTraverse(objNoFactory);

        // factory consulted but returned null
        assertSame("Factory should be consulted", objNoFactory, resolver3.receivedJsonForFactory);
        // traverseFields must have been called
        assertTrue("traverseFields must be called when factory returns null", resolver3.traverseFieldsCalled);
        assertSame("traverseFields should receive the same JsonObject", objNoFactory, resolver3.receivedJsonForTraverse);
    }
}
