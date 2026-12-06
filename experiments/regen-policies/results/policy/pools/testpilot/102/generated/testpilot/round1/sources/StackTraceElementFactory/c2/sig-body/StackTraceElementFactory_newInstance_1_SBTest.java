package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link StackTraceElementFactory#newInstance(Class, JsonObject, Resolver)} method.
 */
public class StackTraceElementFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange – create a fully‑populated JsonObject
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.MyClass");
        json.put(StackTraceElementFactory.METHOD_NAME, "myMethod");
        json.put(StackTraceElementFactory.FILE_NAME, "MyClass.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 42);
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "appClassLoader");
        json.put(StackTraceElementFactory.MODULE_NAME, "my.module");
        json.put(StackTraceElementFactory.MODULE_VERSION, "1.0");

        // Mock Resolver – not used by the factory but required by the signature
        Resolver resolver = Mockito.mock(Resolver.class);

        StackTraceElementFactory factory = new StackTraceElementFactory();

        // Act – invoke the factory
        Object result = factory.newInstance(StackTraceElement.class, json, resolver);
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // Assert – verify that all fields are correctly transferred
        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());

        // -----------------------------------------------------------------
        // Second part – verify fallback handling when line number is null
        JsonObject jsonNoLine = new JsonObject();
        jsonNoLine.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.OtherClass");
        jsonNoLine.put(StackTraceElementFactory.METHOD_NAME, "otherMethod");
        jsonNoLine.put(StackTraceElementFactory.FILE_NAME, "OtherClass.java");
        jsonNoLine.put(StackTraceElementFactory.LINE_NUMBER, null); // simulate missing line number
        jsonNoLine.put(StackTraceElementFactory.CLASS_LOADER_NAME, "appClassLoader");
        jsonNoLine.put(StackTraceElementFactory.MODULE_NAME, "my.module");
        jsonNoLine.put(StackTraceElementFactory.MODULE_VERSION, "1.0");

        Object resultNoLine = factory.newInstance(StackTraceElement.class, jsonNoLine, resolver);
        assertTrue("Result should be a StackTraceElement", resultNoLine instanceof StackTraceElement);
        StackTraceElement steNoLine = (StackTraceElement) resultNoLine;

        // The line number should fall back to -1 when the JSON value is null
        assertEquals(-1, steNoLine.getLineNumber());
        assertEquals("com.example.OtherClass", steNoLine.getClassName());
        assertEquals("otherMethod", steNoLine.getMethodName());
        assertEquals("OtherClass.java", steNoLine.getFileName());
    }
}
