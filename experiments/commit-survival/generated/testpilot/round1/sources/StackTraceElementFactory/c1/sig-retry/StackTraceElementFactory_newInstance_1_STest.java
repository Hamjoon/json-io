package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StackTraceElementFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create the factory and a JsonObject that mimics the JSON representation
        StackTraceElementFactory factory = new StackTraceElementFactory();

        JsonObject json = new JsonObject();
        // The StackTraceElementFactory expects the key "declaringClass" (not "className")
        json.put("declaringClass", "com.example.MyClass");
        json.put("methodName", "myMethod");
        json.put("fileName", "MyClass.java");
        json.put("lineNumber", 42);

        // Resolver is not used by the factory, but we provide a mock to satisfy the signature
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act – invoke the method under test
        Object result = factory.newInstance(StackTraceElement.class, json, resolver);

        // Assert – verify the result is a StackTraceElement with the expected values
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());
    }
}
