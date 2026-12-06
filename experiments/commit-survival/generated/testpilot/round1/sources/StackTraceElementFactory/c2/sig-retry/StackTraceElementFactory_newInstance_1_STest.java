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
        // Arrange: create a JsonObject that mimics the JSON representation expected by the factory.
        // The factory looks for the keys "declaringClass", "methodName", "fileName" and "lineNumber".
        JsonObject json = new JsonObject();
        json.put("declaringClass", "com.example.MyClass"); // <-- correct key name
        json.put("methodName", "myMethod");
        json.put("fileName", "MyClass.java");
        json.put("lineNumber", 42);   // Integer works; the factory also accepts Long

        // Resolver is not used by the factory, but we must supply a non‑null instance.
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act: invoke the factory.
        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, resolver);

        // Assert: the result is a StackTraceElement with the expected values.
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());
    }
}
