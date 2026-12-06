package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class StackTraceElementFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // Retrieve the constant field names used by the factory via reflection
        Class<?> factoryCls = StackTraceElementFactory.class;
        String DECLARING_CLASS   = (String) factoryCls.getDeclaredField("DECLARING_CLASS").get(null);
        String METHOD_NAME       = (String) factoryCls.getDeclaredField("METHOD_NAME").get(null);
        String FILE_NAME         = (String) factoryCls.getDeclaredField("FILE_NAME").get(null);
        String LINE_NUMBER       = (String) factoryCls.getDeclaredField("LINE_NUMBER").get(null);
        String CLASS_LOADER_NAME = (String) factoryCls.getDeclaredField("CLASS_LOADER_NAME").get(null);
        String MODULE_NAME       = (String) factoryCls.getDeclaredField("MODULE_NAME").get(null);
        String MODULE_VERSION    = (String) factoryCls.getDeclaredField("MODULE_VERSION").get(null);

        // -----------------------------------------------------------------
        // First scenario: all fields present, line number supplied
        // -----------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put(DECLARING_CLASS,   "com.example.MyClass");
        json.put(METHOD_NAME,       "myMethod");
        json.put(FILE_NAME,         "MyClass.java");
        json.put(LINE_NUMBER,       42);
        json.put(CLASS_LOADER_NAME, "appClassLoader");
        json.put(MODULE_NAME,       "my.module");
        json.put(MODULE_VERSION,    "1.0");

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, null);

        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;
        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());

        // -----------------------------------------------------------------
        // Second scenario: line number missing (null) – should become -1
        // -----------------------------------------------------------------
        JsonObject json2 = new JsonObject();
        json2.put(DECLARING_CLASS, "com.example.OtherClass");
        json2.put(METHOD_NAME,     "otherMethod");
        json2.put(FILE_NAME,       "OtherClass.java");
        json2.put(LINE_NUMBER,     null); // explicit null

        Object result2 = factory.newInstance(StackTraceElement.class, json2, null);
        assertTrue("Result should be a StackTraceElement", result2 instanceof StackTraceElement);
        StackTraceElement ste2 = (StackTraceElement) result2;
        assertEquals("com.example.OtherClass", ste2.getClassName());
        assertEquals("otherMethod", ste2.getMethodName());
        assertEquals("OtherClass.java", ste2.getFileName());
        assertEquals(-1, ste2.getLineNumber());
    }
}
