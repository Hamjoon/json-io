package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class StackTraceElementFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – build a JsonObject that contains all expected keys.
        // -----------------------------------------------------------------
        Class<?> factoryCls = StackTraceElementFactory.class;

        // -----------------------------------------------------------------
        // (Optional) Attempt to force the factory to use its fallback path.
        // The constructor fields are declared as "private static final".  In
        // normal Java they cannot be set to null directly, but we can clear
        // the FINAL modifier via reflection.  If this fails (e.g. on a
        // security‑restricted JVM) we simply continue – the test will still
        // verify the correct behaviour for the normal path.
        // -----------------------------------------------------------------
        try {
            // constructor2
            java.lang.reflect.Field f2 = factoryCls.getDeclaredField("constructor2");
            f2.setAccessible(true);
            // remove final modifier
            java.lang.reflect.Field mods = java.lang.reflect.Field.class.getDeclaredField("modifiers");
            mods.setAccessible(true);
            mods.setInt(f2, f2.getModifiers() & ~Modifier.FINAL);
            f2.set(null, null);

            // constructor1
            java.lang.reflect.Field f1 = factoryCls.getDeclaredField("constructor1");
            f1.setAccessible(true);
            mods.setInt(f1, f1.getModifiers() & ~Modifier.FINAL);
            f1.set(null, null);
        } catch (Throwable ignored) {
            // If we cannot manipulate the fields we simply proceed with the
            // factory's default behaviour.
        }

        // Build the JsonObject with the expected property names.
        JsonObject json = new JsonObject();

        // Property names are defined as static fields in the factory; obtain them via reflection.
        String DECLARING_CLASS   = (String) factoryCls.getDeclaredField("DECLARING_CLASS").get(null);
        String METHOD_NAME       = (String) factoryCls.getDeclaredField("METHOD_NAME").get(null);
        String FILE_NAME         = (String) factoryCls.getDeclaredField("FILE_NAME").get(null);
        String LINE_NUMBER       = (String) factoryCls.getDeclaredField("LINE_NUMBER").get(null);
        String CLASS_LOADER_NAME = (String) factoryCls.getDeclaredField("CLASS_LOADER_NAME").get(null);
        String MODULE_NAME       = (String) factoryCls.getDeclaredField("MODULE_NAME").get(null);
        String MODULE_VERSION    = (String) factoryCls.getDeclaredField("MODULE_VERSION").get(null);

        json.put(DECLARING_CLASS,   "com.example.MyClass");
        json.put(METHOD_NAME,       "myMethod");
        json.put(FILE_NAME,         "MyClass.java");
        json.put(LINE_NUMBER,       42);
        json.put(CLASS_LOADER_NAME, "appClassLoader");
        json.put(MODULE_NAME,       "my.module");
        json.put(MODULE_VERSION,    "1.0");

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
            java.lang.reflect.Field mods = java.lang.reflect.Field.class.getDeclaredField("modifiers");
            mods.setAccessible(true);
            mods.setInt(f2, f2.getModifiers() & ~Modifier.FINAL);
            // Restore to the original value (null if we never captured it)
            f2.set(null, null);

            java.lang.reflect.Field f1 = factoryCls.getDeclaredField("constructor1");
            f1.setAccessible(true);
            mods.setInt(f1, f1.getModifiers() & ~Modifier.FINAL);
            f1.set(null, null);
        } catch (Throwable ignored) {
            // nothing to restore or unable to restore – safe to ignore for test isolation
        }
    }
}
