package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link StackTraceElementFactory#newInstance(Class, JsonObject, Resolver)} method.
 * The test verifies that the factory correctly builds a {@link StackTraceElement}
 * from the supplied {@link JsonObject}, including handling of a {@code null}
 * line‑number value (which should result in a line number of {@code -1}).
 */
public class StackTraceElementFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // --------------------------------------------------------------------
        // 1. Normal case – all fields present, line number non‑null
        // --------------------------------------------------------------------
        JsonObject json = Mockito.mock(JsonObject.class);
        Mockito.when(json.get(StackTraceElementFactory.DECLARING_CLASS)).thenReturn("com.example.MyClass");
        Mockito.when(json.get(StackTraceElementFactory.METHOD_NAME)).thenReturn("myMethod");
        Mockito.when(json.get(StackTraceElementFactory.FILE_NAME)).thenReturn("MyClass.java");
        Mockito.when(json.get(StackTraceElementFactory.LINE_NUMBER)).thenReturn(42);
        // optional fields that the factory may look for – we return null to force the fallback path
        Mockito.when(json.get(StackTraceElementFactory.CLASS_LOADER_NAME)).thenReturn(null);
        Mockito.when(json.get(StackTraceElementFactory.MODULE_NAME)).thenReturn(null);
        Mockito.when(json.get(StackTraceElementFactory.MODULE_VERSION)).thenReturn(null);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, (Resolver) null);
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());

        // --------------------------------------------------------------------
        // 2. Edge case – line number is null (should become -1)
        // --------------------------------------------------------------------
        JsonObject jsonNullLine = Mockito.mock(JsonObject.class);
        Mockito.when(jsonNullLine.get(StackTraceElementFactory.DECLARING_CLASS)).thenReturn("com.example.OtherClass");
        Mockito.when(jsonNullLine.get(StackTraceElementFactory.METHOD_NAME)).thenReturn("otherMethod");
        Mockito.when(jsonNullLine.get(StackTraceElementFactory.FILE_NAME)).thenReturn("OtherClass.java");
        Mockito.when(jsonNullLine.get(StackTraceElementFactory.LINE_NUMBER)).thenReturn(null);
        Mockito.when(jsonNullLine.get(StackTraceElementFactory.CLASS_LOADER_NAME)).thenReturn(null);
        Mockito.when(jsonNullLine.get(StackTraceElementFactory.MODULE_NAME)).thenReturn(null);
        Mockito.when(jsonNullLine.get(StackTraceElementFactory.MODULE_VERSION)).thenReturn(null);

        Object result2 = factory.newInstance(StackTraceElement.class, jsonNullLine, (Resolver) null);
        assertTrue("Result should be a StackTraceElement", result2 instanceof StackTraceElement);
        StackTraceElement ste2 = (StackTraceElement) result2;

        assertEquals("com.example.OtherClass", ste2.getClassName());
        assertEquals("otherMethod", ste2.getMethodName());
        assertEquals("OtherClass.java", ste2.getFileName());
        assertEquals(-1, ste2.getLineNumber());
    }
}
