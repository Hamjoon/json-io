package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StackTraceElementFactoryTest {

    private StackTraceElementFactory factory;

    // Keep original constructors so we can restore them after the test that manipulates them
    private Constructor<?> originalConstructor1;
    private Constructor<?> originalConstructor2;

    @Before
    public void setUp() throws Exception {
        factory = new StackTraceElementFactory();

        // Save original static constructor references
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        originalConstructor1 = (Constructor<?>) f1.get(null);
        originalConstructor2 = (Constructor<?>) f2.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original static constructor references (important for other tests)
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        f1.set(null, originalConstructor1);
        f2.set(null, originalConstructor2);
    }

    /**
     * Helper that builds a JsonObject containing the required keys for a StackTraceElement.
     */
    private JsonObject buildJsonObject(String declaringClass,
                                       String methodName,
                                       String fileName,
                                       Number lineNumber,
                                       String classLoaderName,
                                       String moduleName,
                                       String moduleVersion) {
        Map<Object, Object> map = new HashMap<>();
        map.put(StackTraceElementFactory.DECLARING_CLASS, declaringClass);
        map.put(StackTraceElementFactory.METHOD_NAME, methodName);
        map.put(StackTraceElementFactory.FILE_NAME, fileName);
        map.put(StackTraceElementFactory.LINE_NUMBER, lineNumber);
        map.put(StackTraceElementFactory.CLASS_LOADER_NAME, classLoaderName);
        map.put(StackTraceElementFactory.MODULE_NAME, moduleName);
        map.put(StackTraceElementFactory.MODULE_VERSION, moduleVersion);

        JsonObject json = new JsonObject();
        json.putAll(map);
        return json;
    }

    @Test
    public void testNewInstanceCreatesCorrectStackTraceElement() {
        String declaringClass = "com.example.MyClass";
        String methodName = "myMethod";
        String fileName = "MyClass.java";
        int lineNumber = 42;
        String classLoaderName = "appClassLoader";
        String moduleName = "my.module";
        String moduleVersion = "1.0.0";

        JsonObject json = buildJsonObject(declaringClass, methodName, fileName,
                lineNumber, classLoaderName, moduleName, moduleVersion);

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);

        StackTraceElement ste = (StackTraceElement) result;
        assertEquals(declaringClass, ste.getClassName());
        assertEquals(methodName, ste.getMethodName());
        assertEquals(fileName, ste.getFileName());
        assertEquals(lineNumber, ste.getLineNumber());
    }

    @Test
    public void testIsObjectFinalReturnsTrue() {
        assertTrue("Factory should report object as final", factory.isObjectFinal());
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullLineNumberThrowsNPE() {
        JsonObject json = buildJsonObject("c", "m", "f", null,
                "loader", "mod", "ver");

        // This call is expected to throw NullPointerException because lineNumber is null
        factory.newInstance(StackTraceElement.class, json, null);
    }

    @Test
    public void testNewInstanceHandlesNegativeLineNumber() {
        JsonObject json = buildJsonObject("c", "m", "f", -5,
                null, null, null);

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;
        assertEquals(-5, ste.getLineNumber());
    }

    @Test
    public void testNewInstanceHandlesVeryLargeLineNumber() {
        int huge = Integer.MAX_VALUE;
        JsonObject json = buildJsonObject("c", "m", "f", huge,
                null, null, null);

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;
        assertEquals(huge, ste.getLineNumber());
    }

    @Test
    public void testFallbackPathWhenReflectionConstructorsAreUnavailable() throws Exception {
        // Force both reflective constructors to be null to trigger the fallback path
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        f1.set(null, null);
        f2.set(null, null);

        JsonObject json = buildJsonObject("fallback.Class", "fallbackMethod",
                "Fallback.java", 123, null, null, null);

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue("Result should still be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;
        assertEquals("fallback.Class", ste.getClassName());
        assertEquals("fallbackMethod", ste.getMethodName());
        assertEquals("Fallback.java", ste.getFileName());
        assertEquals(123, ste.getLineNumber());
    }
}
