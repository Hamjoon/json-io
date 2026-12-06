package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThrowableFactory_newInstance_1_SBTest {

    /** A simple exception type with the (String,Throwable) constructor used by the factory. */
    public static class MyException extends Exception {
        public MyException(String message) { super(message); }
        public MyException(String message, Throwable cause) { super(message, cause); }
    }

    @Test
    public void testNewInstance() {
        // ----- Arrange -------------------------------------------------------
        // Mock the JsonObject that represents the root throwable description
        JsonObject rootObj = Mockito.mock(JsonObject.class);
        // message
        Mockito.when(rootObj.get(ThrowableFactory.DETAIL_MESSAGE)).thenReturn("test message");

        // ----- Cause ---------------------------------------------------------
        // Mock the JsonObject that represents the cause
        JsonObject causeObj = Mockito.mock(JsonObject.class);
        Mockito.when(rootObj.get(ThrowableFactory.CAUSE)).thenReturn(causeObj);
        // The resolver will turn the cause JsonObject into a real Throwable
        IllegalArgumentException causeThrowable = new IllegalArgumentException("cause");
        // ----- Stack trace ----------------------------------------------------
        JsonObject steObj = Mockito.mock(JsonObject.class);
        JsonObject[] stackArray = new JsonObject[] { steObj };
        Mockito.when(rootObj.get(ThrowableFactory.STACK_TRACE)).thenReturn(stackArray);
        StackTraceElement expectedSte = new StackTraceElement("MyClass", "myMethod", "MyClass.java", 42);

        // ----- Resolver mock -------------------------------------------------
        Resolver resolver = Mockito.mock(Resolver.class);
        // conversion of cause
        Mockito.when(resolver.toJavaObjects(causeObj, Throwable.class)).thenReturn(causeThrowable);
        // conversion of stack trace element
        Mockito.when(resolver.toJavaObjects(steObj, StackTraceElement.class)).thenReturn(expectedSte);
        // getConverter is required by ClassUtilities; returning null is acceptable for this test
        Mockito.when(resolver.getConverter()).thenReturn(null);

        // ----- Act -----------------------------------------------------------
        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(MyException.class, rootObj, resolver);

        // ----- Assert ---------------------------------------------------------
        assertThat(result, instanceOf(MyException.class));
        MyException ex = (MyException) result;

        // message should be exactly what we supplied
        assertEquals("test message", ex.getMessage());

        // cause should be the one produced by the resolver
        assertSame(causeThrowable, ex.getCause());

        // stack trace should contain the element we supplied
        StackTraceElement[] trace = ex.getStackTrace();
        assertNotNull(trace);
        assertThat(trace.length, is(1));
        assertEquals(expectedSte, trace[0]);
    }
}
