package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@link StackTraceElementFactory#newInstance(Class, JsonObject, Resolver)} method.
 */
public class StackTraceElementFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange: build a JsonObject that mimics the JSON representation of a StackTraceElement.
        // The factory expects the key "declaringClass" (not "className") for the class name.
        JsonObject json = new JsonObject();
        json.put("declaringClass", "com.example.MyClass");
        json.put("methodName", "myMethod");
        json.put("fileName", "MyClass.java");
        json.put("lineNumber", 42);

        // Resolver is not used by the factory for StackTraceElement, but we provide a mock to satisfy the signature.
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act: invoke the factory.
        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, resolver);

        // Assert: the result must be a StackTraceElement with the expected values.
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertThat(ste.getClassName(), is("com.example.MyClass"));
        assertThat(ste.getMethodName(), is("myMethod"));
        assertThat(ste.getFileName(), is("MyClass.java"));
        assertThat(ste.getLineNumber(), is(42));
    }
}
