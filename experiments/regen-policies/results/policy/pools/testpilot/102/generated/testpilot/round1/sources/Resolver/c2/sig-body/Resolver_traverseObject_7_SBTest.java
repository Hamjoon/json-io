package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_traverseObject_7_SBTest {

    // Simple concrete subclass of Resolver so we can instantiate it.
    static class TestResolver extends Resolver {
        @Override
        protected Object readWithFactoryIfExists(JsonObject jsonObj, Object something) {
            return null; // default – overridden in the test where needed
        }

        @Override
        protected void traverseFields(JsonObject jsonObj) {
            // default – overridden in the test where needed
        }
    }

    @Test
    public void testTraverseObject() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: jsonObj.isFinished == true  →  early return, nothing else happens
        // -----------------------------------------------------------------
        JsonObject finishedObj = mock(JsonObject.class);
        // force the protected field `isFinished` to true via reflection
        Field finishedField = JsonObject.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(finishedObj, true);

        TestResolver resolverFinished = spy(new TestResolver());
        resolverFinished.traverseObject(finishedObj);

        // verify that no further processing was performed
        verify(resolverFinished, never()).readWithFactoryIfExists(any(JsonObject.class), isNull());
        verify(resolverFinished, never()).traverseFields(any(JsonObject.class));
        verify(finishedObj, never()).setTarget(any());

        // -----------------------------------------------------------------
        // Scenario 2: jsonObj.isFinished == false and factory returns a non‑null object
        // → setTarget is called with the factory result, traverseFields is NOT called
        // -----------------------------------------------------------------
        JsonObject factoryObj = mock(JsonObject.class);
        Field notFinishedField = JsonObject.class.getDeclaredField("isFinished");
        notFinishedField.setAccessible(true);
        notFinishedField.setBoolean(factoryObj, false);

        TestResolver resolverFactory = spy(new TestResolver() {
            @Override
            protected Object readWithFactoryIfExists(JsonObject jsonObj, Object something) {
                return "factoryResult";
            }
        });

        resolverFactory.traverseObject(factoryObj);

        // factory was consulted
        verify(resolverFactory, times(1)).readWithFactoryIfExists(factoryObj, null);
        // traverseFields must NOT be invoked
        verify(resolverFactory, never()).traverseFields(any(JsonObject.class));
        // target must be set to the factory result
        verify(factoryObj, times(1)).setTarget("factoryResult");

        // -----------------------------------------------------------------
        // Scenario 3: jsonObj.isFinished == false, factory returns null
        // → traverseFields is invoked and it sets the target
        // -----------------------------------------------------------------
        JsonObject fieldsObj = mock(JsonObject.class);
        notFinishedField.setBoolean(fieldsObj, false);

        TestResolver resolverFields = spy(new TestResolver() {
            @Override
            protected Object readWithFactoryIfExists(JsonObject jsonObj, Object something) {
                return null; // simulate no factory handling
            }

            @Override
            protected void traverseFields(JsonObject jsonObj) {
                jsonObj.setTarget("fieldsResult");
            }
        });

        resolverFields.traverseObject(fieldsObj);

        // factory consulted and returned null
        verify(resolverFields, times(1)).readWithFactoryIfExists(fieldsObj, null);
        // traverseFields must be invoked
        verify(resolverFields, times(1)).traverseFields(fieldsObj);
        // target must be set by traverseFields
        verify(fieldsObj, times(1)).setTarget("fieldsResult");
    }
}
