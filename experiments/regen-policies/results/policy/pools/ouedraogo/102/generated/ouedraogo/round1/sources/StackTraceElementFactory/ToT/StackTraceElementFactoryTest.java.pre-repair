package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    private StackTraceElementFactory factory;

    // Keep original constructor references so we can restore them after each test
    private Constructor<?> originalConstructor1;
    private Constructor<?> originalConstructor2;

    @Before
    public void setUp() throws Exception {
        factory = new StackTraceElementFactory();

        // Save original constructors
        Field c1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field c2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        c1.setAccessible(true);
        c2.setAccessible(true);
        originalConstructor1 = (Constructor<?>) c1.get(null);
        originalConstructor2 = (Constructor<?>) c2.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original static final fields
        restoreConstructor("constructor1", originalConstructor1);
        restoreConstructor("constructor2", originalConstructor2);
    }

    /**
     * Helper that forces a static final field to a new value via reflection.
     */
    private void restoreConstructor(String fieldName, Constructor<?> value) throws Exception {
        Field field = StackTraceElementFactory.class.getDeclaredField(fieldName);
        field.setAccessible(true);

        // Remove final modifier
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        field.set(null, value);
    }

    /**
     * Creates a JsonObject populated with all the expected keys.
     */
    private JsonObject createFullJsonObject(String declaringClass,
                                            String methodName,
                                            String fileName,
                                            Integer lineNumber,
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
    public void testNewInstanceUsesSevenArgConstructorWhenAvailable() {
        // The JDK 9+ runtime should provide the 7‑arg constructor.
        JsonObject json = createFullJsonObject(
                "com.example.MyClass",
                "myMethod",
                "MyClass.java",
                42,
                "appClassLoader",
                "my.module",
                "1.0.0"
        );

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());

        // JDK 9+ adds these accessor methods; they return null if the constructor wasn't used.
        assertEquals("appClassLoader", ste.getClassLoaderName());
        assertEquals("my.module", ste.getModuleName());
        assertEquals("1.0.0", ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceFallsBackToFourArgConstructorWhenSevenArgMissing() throws Exception {
        // Force constructor2 to be null to simulate a JDK without the 7‑arg constructor.
        Field c2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        c2.setAccessible(true);
        // Remove final modifier
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(c2, c2.getModifiers() & ~Modifier.FINAL);
        c2.set(null, null);

        JsonObject json = createFullJsonObject(
                "com.example.FallbackClass",
                "fallbackMethod",
                "Fallback.java",
                100,
                "shouldBeIgnored",
                "ignored.module",
                "0.0"
        );

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.FallbackClass", ste.getClassName());
        assertEquals("fallbackMethod", ste.getMethodName());
        assertEquals("Fallback.java", ste.getFileName());
        assertEquals(100, ste.getLineNumber());

        // Since the 7‑arg constructor was not used, these values should be null.
        assertNull(ste.getClassLoaderName());
        assertNull(ste.getModuleName());
        assertNull(ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceFallbackDirectWhenAllReflectionFails() throws Exception {
        // Null out both constructors to force the direct StackTraceElement constructor path.
        restoreConstructor("constructor1", null);
        restoreConstructor("constructor2", null);

        JsonObject json = createFullJsonObject(
                "com.example.DirectClass",
                "directMethod",
                "Direct.java",
                7,
                "ignoredLoader",
                "ignoredMod",
                "ignoredVer"
        );

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.DirectClass", ste.getClassName());
        assertEquals("directMethod", ste.getMethodName());
        assertEquals("Direct.java", ste.getFileName());
        assertEquals(7, ste.getLineNumber());

        // Direct constructor does not set the new JDK‑9 fields.
        assertNull(ste.getClassLoaderName());
        assertNull(ste.getModuleName());
        assertNull(ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceHandlesMissingLineNumberGracefully() {
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.NoLine");
        json.put(StackTraceElementFactory.METHOD_NAME, "noLineMethod");
        json.put(StackTraceElementFactory.FILE_NAME, "NoLine.java");
        // LINE_NUMBER intentionally omitted

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.NoLine", ste.getClassName());
        assertEquals("noLineMethod", ste.getMethodName());
        assertEquals("NoLine.java", ste.getFileName());

        // When line number is missing the factory uses -1
        assertEquals(-1, ste.getLineNumber());
    }

    @Test
    public void testIsObjectFinalReturnsTrue() {
        assertTrue("Factory should report object as final", factory.isObjectFinal());
    }
}
