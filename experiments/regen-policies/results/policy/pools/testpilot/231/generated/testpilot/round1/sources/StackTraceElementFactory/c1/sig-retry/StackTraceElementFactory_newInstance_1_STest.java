package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StackTraceElementFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class StackTraceElementFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create a JsonObject that mimics the JSON representation of a StackTraceElement.
        // The StackTraceElementFactory expects the field name "declaringClass" (not "className").
        JsonObject json = new JsonObject();
        json.put("declaringClass", "com.example.MyClass");
        json.put("methodName", "myMethod");
        json.put("fileName", "MyClass.java");
        json.put("lineNumber", 42);

        // A Resolver is required by the API but not used by StackTraceElementFactory.
        // Use a Mockito mock to satisfy the contract.
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act – invoke the factory.
        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, resolver);

        // Assert – the result should be a StackTraceElement with the expected values.
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());
    }
}
