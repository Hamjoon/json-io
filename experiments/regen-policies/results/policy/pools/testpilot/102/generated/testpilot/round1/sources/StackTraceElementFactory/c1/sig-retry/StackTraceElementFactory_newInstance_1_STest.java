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
        // Arrange: create a JsonObject that mimics the JSON representation of a StackTraceElement.
        // The json‑io library uses the property name "declaringClass" (not "className").
        JsonObject jObj = new JsonObject();
        jObj.put("declaringClass", "com.example.MyClass");
        jObj.put("methodName", "myMethod");
        jObj.put("fileName", "MyClass.java");
        jObj.put("lineNumber", 42);

        // Resolver is not used by StackTraceElementFactory for this operation, but we provide a mock.
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act: invoke the factory.
        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, jObj, resolver);

        // Assert: the result should be a StackTraceElement with the expected values.
        assertNotNull("Factory returned null", result);
        assertTrue("Factory did not return a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());
    }
}
