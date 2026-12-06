package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.MetaUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    private StackTraceElementFactory factory;

    // Keep original constructor references so we can restore them after each test
    private Constructor<?> originalConstructor1;
    private Constructor<?> originalConstructor2;

    @Before
    public void setUp() throws Exception {
        factory = new StackTraceElementFactory();

        // Store the original static constructor references
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        originalConstructor1 = (Constructor<?>) f1.get(null);
        originalConstructor2 = (Constructor<?>) f2.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original static constructor references
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        f1.set(null, originalConstructor1);
        f2.set(null, originalConstructor2);
    }

    /**
     * Helper that creates a JsonObject populated with the keys required by
     * {@link StackTraceElementFactory#newInstance(Class, JsonObject, Resolver)}.
     */
    private JsonObject createFullJsonObject(String declaringClass,
                                            String methodName,
                                            String fileName,
                                            int lineNumber,
                                            String classLoaderName,
                                            String moduleName,
                                            String moduleVersion) {
        JsonObject obj = new JsonObject();
        obj.put(StackTraceElementFactory.DECLARING_CLASS, declaringClass);
        obj.put(StackTraceElementFactory.METHOD_NAME, methodName);
        obj.put(StackTraceElementFactory.FILE_NAME, fileName);
        obj.put(StackTraceElementFactory.LINE_NUMBER, lineNumber);
        obj.put(StackTraceElementFactory.CLASS_LOADER_NAME, classLoaderName);
        obj.put(StackTraceElementFactory.MODULE_NAME, moduleName);
        obj.put(StackTraceElementFactory.MODULE_VERSION, moduleVersion);
        return obj;
    }

    @Test
    public void testNewInstanceUsesConstructor2WhenAvailable() {
        // Arrange – all fields are supplied
        String declaringClass = "com.example.MyClass";
        String methodName = "myMethod";
        String fileName = "MyClass.java";
        int lineNumber = 42;
        String classLoaderName = "app";
        String moduleName = "my.module";
        String moduleVersion = "1.2.3";

        JsonObject json = createFullJsonObject(declaringClass, methodName, fileName,
                lineNumber, classLoaderName, moduleName, moduleVersion);

        // Act
        Object result = factory.newInstance(StackTraceElement.class, json, null);

        // Assert – we must have a StackTraceElement with the seven‑parameter values
        assertTrue("Result must be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals(declaringClass, ste.getClassName());
        assertEquals(methodName, ste.getMethodName());
        assertEquals(fileName, ste.getFileName());
        assertEquals(lineNumber, ste.getLineNumber());

        // Java 9+ adds the three extra getters – they return null on older JDKs,
        // but on a JDK that supports the 7‑arg constructor they should contain the supplied values.
        // Guard the assertions with a check for method existence to keep the test JDK‑agnostic.
        try {
            assertEquals(classLoaderName, ste.getClassLoaderName());
            assertEquals(moduleName, ste.getModuleName());
            assertEquals(moduleVersion, ste.getModuleVersion());
        } catch (NoSuchMethodError e) {
            // Running on a JDK that does not expose the extra getters – ignore.
        }
    }

    @Test
    public void testNewInstanceFallsBackToConstructor1WhenConstructor2IsNull() throws Exception {
        // Simulate the environment where the 7‑arg constructor is unavailable.
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f2.setAccessible(true);
        f2.set(null, null); // make constructor2 null

        // Arrange – only the 4‑arg fields are relevant
        String declaringClass = "com.example.Fallback";
        String methodName = "fallbackMethod";
        String fileName = "Fallback.java";
        int lineNumber = 99;

        JsonObject json = createFullJsonObject(declaringClass, methodName, fileName,
                lineNumber, null, null, null);

        // Act
        Object result = factory.newInstance(StackTraceElement.class, json, null);

        // Assert
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals(declaringClass, ste.getClassName());
        assertEquals(methodName, ste.getMethodName());
        assertEquals(fileName, ste.getFileName());
        assertEquals(lineNumber, ste.getLineNumber());
    }

    @Test
    public void testNewInstanceFallsBackToDirectConstructionWhenBothConstructorsAreNull() throws Exception {
        // Null both static constructors
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        f1.set(null, null);
        f2.set(null, null);

        // Arrange
        String declaringClass = "com.example.Direct";
        String methodName = "directMethod";
        String fileName = "Direct.java";
        int lineNumber = 7;

        JsonObject json = createFullJsonObject(declaringClass, methodName, fileName,
                lineNumber, null, null, null);

        // Act
        Object result = factory.newInstance(StackTraceElement.class, json, null);

        // Assert
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals(declaringClass, ste.getClassName());
        assertEquals(methodName, ste.getMethodName());
        assertEquals(fileName, ste.getFileName());
        assertEquals(lineNumber, ste.getLineNumber());
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceThrowsWhenLineNumberIsMissing() {
        // Arrange – lineNumber is deliberately omitted (null)
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "a");
        json.put(StackTraceElementFactory.METHOD_NAME, "b");
        json.put(StackTraceElementFactory.FILE_NAME, "c");
        json.put(StackTraceElementFactory.LINE_NUMBER, null); // will cause NPE

        // Act – expect NPE
        factory.newInstance(StackTraceElement.class, json, null);
    }

    @Test
    public void testIsObjectFinalReturnsTrue() {
        assertTrue("Factory should report object as final", factory.isObjectFinal());
    }
}
