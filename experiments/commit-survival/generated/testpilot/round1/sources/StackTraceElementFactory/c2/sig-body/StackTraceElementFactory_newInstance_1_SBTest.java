package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class StackTraceElementFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Build a JsonObject that mimics the JSON representation of a StackTraceElement
        JsonObject json = new JsonObject();
        json.put("declaringClass", "com.example.MyClass");
        json.put("methodName", "myMethod");
        json.put("fileName", "MyClass.java");
        json.put("lineNumber", 42);
        // The following fields are used only when the JDK provides the newer constructor (Java 9+)
        json.put("classLoaderName", "appClassLoader");
        json.put("moduleName", "my.module");
        json.put("moduleVersion", "1.0");

        // The factory under test
        StackTraceElementFactory factory = new StackTraceElementFactory();

        // Invoke the method under test
        Object result = factory.newInstance(StackTraceElement.class, json, null);

        // Verify the result is a StackTraceElement with the expected values
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());
    }
}
