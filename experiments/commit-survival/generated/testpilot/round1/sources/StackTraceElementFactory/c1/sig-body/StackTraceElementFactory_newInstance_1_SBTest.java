package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Map;

import static org.junit.Assert.*;

public class StackTraceElementFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – force the factory to take the fallback path (no reflection
        // constructors) and build a JsonObject that contains all expected keys.
        // -----------------------------------------------------------------
        Class<?> factoryCls = StackTraceElementFactory.class;

        // Save original constructor fields (they are private static)
        Constructor<?> origCtor2 = null;
        Constructor<?> origCtor1 = null;
        try {
            java.lang.reflect.Field f2 = factoryCls.getDeclaredField("constructor2");
            f2.setAccessible(true);
            origCtor2 = (Constructor<?>) f2.get(null);
            f2.set(null, null);                     // null‑out to force fallback

            java.lang.reflect.Field f1 = factoryCls.getDeclaredField("constructor1");
            f1.setAccessible(true);
            origCtor1 = (Constructor<?>) f1.get(null);
            f1.set(null, null);                     // null‑out to force fallback
        } catch (NoSuchFieldException ignored) {
            // If the fields are not present the factory already uses the fallback.
        }

        // Build the JsonObject with the expected property names.
        JsonObject json = new JsonObject();
        // The property names are defined as static fields in the factory; obtain them via reflection.
        String DECLARING_CLASS = (String) factoryCls.getDeclaredField("DECLARING_CLASS").get(null);
        String METHOD_NAME     = (String) factoryCls.getDeclaredField("METHOD_NAME").get(null);
        String FILE_NAME       = (String) factoryCls.getDeclaredField("FILE_NAME").get(null);
        String LINE_NUMBER     = (String) factoryCls.getDeclaredField("LINE_NUMBER").get(null);
        String CLASS_LOADER_NAME = (String) factoryCls.getDeclaredField("CLASS_LOADER_NAME").get(null);
        String MODULE_NAME       = (String) factoryCls.getDeclaredField("MODULE_NAME").get(null);
        String MODULE_VERSION    = (String) factoryCls.getDeclaredField("MODULE_VERSION").get(null);

        json.put(DECLARING_CLASS, "com.example.MyClass");
        json.put(METHOD_NAME, "myMethod");
        json.put(FILE_NAME, "MyClass.java");
        json.put(LINE_NUMBER, 42);
        json.put(CLASS_LOADER_NAME, "appClassLoader");
        json.put(MODULE_NAME, "my.module");
        json.put(MODULE_VERSION, "1.0");

        // -----------------------------------------------------------------
        // Act – invoke the factory method.
        // -----------------------------------------------------------------
        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, (Resolver) null);
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement element = (StackTraceElement) result;

        // -----------------------------------------------------------------
        // Assert – verify that the StackTraceElement contains the supplied data.
        // -----------------------------------------------------------------
        assertEquals("com.example.MyClass", element.getClassName());
        assertEquals("myMethod", element.getMethodName());
        assertEquals("MyClass.java", element.getFileName());
        assertEquals(42, element.getLineNumber());

        // -----------------------------------------------------------------
        // Clean‑up – restore original constructor fields so other tests are not affected.
        // -----------------------------------------------------------------
        try {
            java.lang.reflect.Field f2 = factoryCls.getDeclaredField("constructor2");
            f2.setAccessible(true);
            f2.set(null, origCtor2);
            java.lang.reflect.Field f1 = factoryCls.getDeclaredField("constructor1");
            f1.setAccessible(true);
            f1.set(null, origCtor1);
        } catch (NoSuchFieldException ignored) {
            // nothing to restore
        }
    }
}
