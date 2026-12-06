package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class StackTraceElementFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange – first object with a concrete line number
        StackTraceElementFactory factory = new StackTraceElementFactory();
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.MyClass");
        json.put(StackTraceElementFactory.METHOD_NAME, "myMethod");
        json.put(StackTraceElementFactory.FILE_NAME, "MyClass.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 42);
        // optional fields – they are ignored if the 7‑arg constructor is unavailable
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "app");
        json.put(StackTraceElementFactory.MODULE_NAME, "my.module");
        json.put(StackTraceElementFactory.MODULE_VERSION, "1.0");

        // Act
        Object result = factory.newInstance(StackTraceElement.class, json, (Resolver) null);

        // Assert
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;
        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());

        // -----------------------------------------------------------------
        // Arrange – second object with a null line number (fallback to -1)
        JsonObject jsonNullLine = new JsonObject();
        jsonNullLine.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.OtherClass");
        jsonNullLine.put(StackTraceElementFactory.METHOD_NAME, "otherMethod");
        jsonNullLine.put(StackTraceElementFactory.FILE_NAME, "OtherClass.java");
        jsonNullLine.put(StackTraceElementFactory.LINE_NUMBER, null); // explicit null

        // Act
        Object resultNullLine = factory.newInstance(StackTraceElement.class, jsonNullLine, (Resolver) null);

        // Assert
        assertTrue("Result should be a StackTraceElement", resultNullLine instanceof StackTraceElement);
        StackTraceElement steNull = (StackTraceElement) resultNullLine;
        assertEquals("com.example.OtherClass", steNull.getClassName());
        assertEquals("otherMethod", steNull.getMethodName());
        assertEquals("OtherClass.java", steNull.getFileName());
        assertEquals(-1, steNull.getLineNumber()); // fallback value when line number is missing
    }
}
