package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_traverseObject_7_SBTest {

    // Simple concrete subclass of Resolver so we can instantiate it.
    static class TestResolver extends Resolver {
        // -----------------------------------------------------------------
        // Required abstract method from Resolver – we do not need it for the
        // test, so a dummy implementation is sufficient.
        // -----------------------------------------------------------------
        @Override
        public Object resolveArray(Type type, List<Object> list) {
            return null;
        }

        // -----------------------------------------------------------------
        // The method that traverseObject calls.  We make it public so that
        // Mockito can see it without the overload‑resolution problem.
        // -----------------------------------------------------------------
        @Override
        public Object readWithFactoryIfExists(JsonObject jsonObj, Object something) {
            return null; // default – overridden in the test where needed
        }

        // -----------------------------------------------------------------
        // The method that traverseObject may call after the factory step.
        // It must be public to match the visibility of the method in Resolver.
        // -----------------------------------------------------------------
        @Override
        public void traverseFields(JsonObject jsonObj) {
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
        verify(resolverFinished, never()).readWithFactoryIfExists(any(JsonObject.class), isNull(Object.class));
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
            public Object readWithFactoryIfExists(JsonObject jsonObj, Object something) {
                return "factoryResult";
            }
        });

        resolverFactory.traverseObject(factoryObj);

        // factory was consulted
        verify(resolverFactory, times(1)).readWithFactoryIfExists(eq(factoryObj), isNull(Object.class));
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
            public Object readWithFactoryIfExists(JsonObject jsonObj, Object something) {
                return null; // simulate no factory handling
            }

            @Override
            public void traverseFields(JsonObject jsonObj) {
                jsonObj.setTarget("fieldsResult");
            }
        });

        resolverFields.traverseObject(fieldsObj);

        // factory consulted and returned null
        verify(resolverFields, times(1)).readWithFactoryIfExists(eq(fieldsObj), isNull(Object.class));
        // traverseFields must be invoked
        verify(resolverFields, times(1)).traverseFields(eq(fieldsObj));
        // target must be set by traverseFields
        verify(fieldsObj, times(1)).setTarget("fieldsResult");
    }
}
