package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Resolver;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.Assume;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    /** Keep the original static constructors so we can restore them after each test. */
    private Constructor<?> originalConstructor1;
    private Constructor<?> originalConstructor2;

    @Before
    public void captureOriginalConstructors() throws Exception {
        Field c1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field c2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        c1.setAccessible(true);
        c2.setAccessible(true);
        originalConstructor1 = (Constructor<?>) c1.get(null);
        originalConstructor2 = (Constructor<?>) c2.get(null);
    }

    @After
    public void restoreOriginalConstructors() throws Exception {
        setStaticConstructor("constructor1", originalConstructor1);
        setStaticConstructor("constructor2", originalConstructor2);
    }

    /**
     * Helper that forces a static final field to a new value via reflection.
     * Works for the two private static final Constructor<?> fields in this class.
     */
    private void setStaticConstructor(String fieldName, Constructor<?> value) throws Exception {
        Field f = StackTraceElementFactory.class.getDeclaredField(fieldName);
        f.setAccessible(true);

        // Remove the 'final' modifier (Java 12+ may require additional steps, but setAccessible is enough for tests).
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

        f.set(null, value);
    }

    /**
     * Builds a JsonObject containing all required keys for the factory.
     */
    private JsonObject buildJsonObject(String declaringClass,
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
        obj.put(StackTraceElementFactory.LINE_NUMBER, Integer.valueOf(lineNumber));
        obj.put(StackTraceElementFactory.CLASS_LOADER_NAME, classLoaderName);
        obj.put(StackTraceElementFactory.MODULE_NAME, moduleName);
        obj.put(StackTraceElementFactory.MODULE_VERSION, moduleVersion);
        return obj;
    }

    /**
     * Test that when the 7‑argument constructor (constructor2) is present and usable,
     * the factory uses it and the resulting StackTraceElement contains the module
     * and class‑loader information.
     */
    @Test
    public void testNewInstanceUsesConstructor2WhenAvailable() throws Exception {
        // Try to obtain the 7‑argument constructor that matches the order used in the factory.
        Constructor<?> ctor2 = null;
        try {
            ctor2 = StackTraceElement.class.getConstructor(
                    String.class, String.class, String.class,
                    String.class, String.class, String.class, int.class);
        } catch (NoSuchMethodException ignored) {
            // JDK version does not have this exact signature – skip the test.
        }
        Assume.assumeTrue("7‑arg StackTraceElement constructor not available on this JDK", ctor2 != null);

        // Force the factory to use this constructor.
        setStaticConstructor("constructor2", ctor2);
        // Ensure constructor1 is still the normal 4‑arg constructor.
        setStaticConstructor("constructor1", StackTraceElement.class.getConstructor(String.class, String.class, String.class, int.class));

        String declaringClass = "com.example.MyClass";
        String methodName = "myMethod";
        String fileName = "MyClass.java";
        int lineNumber = 42;
        String classLoaderName = "appClassLoader";
        String moduleName = "my.module";
        String moduleVersion = "1.2.3";

        JsonObject json = buildJsonObject(declaringClass, methodName, fileName, lineNumber,
                classLoaderName, moduleName, moduleVersion);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // Verify the basic fields.
        assertEquals(declaringClass, ste.getClassName());
        assertEquals(methodName, ste.getMethodName());
        assertEquals(fileName, ste.getFileName());
        assertEquals(lineNumber, ste.getLineNumber());

        // Verify the module‑related fields (available on JDK 9+).
        // These getters return null on older JDKs, so we check only when the factory used constructor2.
        assertEquals(classLoaderName, ste.getClassLoaderName());
        assertEquals(moduleName, ste.getModuleName());
        assertEquals(moduleVersion, ste.getModuleVersion());
    }

    /**
     * Test that when constructor2 is unavailable (null) the factory correctly falls back
     * to the 4‑argument constructor (constructor1) and creates a StackTraceElement without
     * module information.
     */
    @Test
    public void testNewInstanceFallsBackToConstructor1WhenConstructor2Missing() throws Exception {
        // Force constructor2 to be null.
        setStaticConstructor("constructor2", null);
        // Ensure constructor1 is the normal 4‑arg constructor.
        Constructor<?> ctor1 = StackTraceElement.class.getConstructor(String.class, String.class, String.class, int.class);
        setStaticConstructor("constructor1", ctor1);

        String declaringClass = "com.example.FallbackClass";
        String methodName = "fallbackMethod";
        String fileName = "FallbackClass.java";
        int lineNumber = 99;
        String classLoaderName = "loaderX";
        String moduleName = "moduleX";
        String moduleVersion = "0.0.1";

        JsonObject json = buildJsonObject(declaringClass, methodName, fileName, lineNumber,
                classLoaderName, moduleName, moduleVersion);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // Basic fields must match.
        assertEquals(declaringClass, ste.getClassName());
        assertEquals(methodName, ste.getMethodName());
        assertEquals(fileName, ste.getFileName());
        assertEquals(lineNumber, ste.getLineNumber());

        // Since constructor2 was not used, module‑related getters should be null.
        assertNull("ClassLoaderName should be null when constructor2 not used", ste.getClassLoaderName());
        assertNull("ModuleName should be null when constructor2 not used", ste.getModuleName());
        assertNull("ModuleVersion should be null when constructor2 not used", ste.getModuleVersion());
    }

    /**
     * Test that when constructor2 exists but its reflective invocation fails
     * (e.g., due to argument mismatch), the factory gracefully falls back to constructor1.
     */
    @Test
    public void testFallbackToConstructor1WhenConstructor2Fails() throws Exception {
        // Use a constructor that will definitely throw an IllegalArgumentException when invoked
        // (e.g., the String(String) constructor expects a single argument).
        Constructor<?> failingCtor = String.class.getConstructor(String.class);
        setStaticConstructor("constructor2", failingCtor);
        // Ensure constructor1 is the proper 4‑arg constructor.
        Constructor<?> ctor1 = StackTraceElement.class.getConstructor(String.class, String.class, String.class, int.class);
        setStaticConstructor("constructor1", ctor1);

        String declaringClass = "com.example.FailureClass";
        String methodName = "failureMethod";
        String fileName = "FailureClass.java";
        int lineNumber = 123;
        String classLoaderName = "loaderFail";
        String moduleName = "moduleFail";
        String moduleVersion = "9.9.9";

        JsonObject json = buildJsonObject(declaringClass, methodName, fileName, lineNumber,
                classLoaderName, moduleName, moduleVersion);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // Verify that the fallback succeeded and the basic fields are correct.
        assertEquals(declaringClass, ste.getClassName());
        assertEquals(methodName, ste.getMethodName());
        assertEquals(fileName, ste.getFileName());
        assertEquals(lineNumber, ste.getLineNumber());

        // Because the failing constructor was not used, module info should be null.
        assertNull(ste.getClassLoaderName());
        assertNull(ste.getModuleName());
        assertNull(ste.getModuleVersion());
    }

    /**
     * Simple sanity test for the isObjectFinal() method.
     */
    @Test
    public void testIsObjectFinal() {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        assertTrue("Factory should report object is final", factory.isObjectFinal());
    }
}
