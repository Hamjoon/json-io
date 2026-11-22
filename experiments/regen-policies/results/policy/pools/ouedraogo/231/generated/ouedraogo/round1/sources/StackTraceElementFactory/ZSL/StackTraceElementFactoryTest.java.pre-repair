package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    private Constructor<?> originalConstructor1;
    private Constructor<?> originalConstructor2;

    @Before
    public void captureOriginalConstructors() throws Exception {
        // Save original constructors so we can restore them after each test
        java.lang.reflect.Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        java.lang.reflect.Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        originalConstructor1 = (Constructor<?>) f1.get(null);
        originalConstructor2 = (Constructor<?>) f2.get(null);
    }

    @After
    public void restoreOriginalConstructors() throws Exception {
        // Restore the static final fields to their original values
        setStaticFinalField("constructor1", originalConstructor1);
        setStaticFinalField("constructor2", originalConstructor2);
    }

    /** Helper to replace a private static final field via reflection. */
    private void setStaticFinalField(String fieldName, Object newValue) throws Exception {
        java.lang.reflect.Field field = StackTraceElementFactory.class.getDeclaredField(fieldName);
        field.setAccessible(true);

        // Remove final modifier
        java.lang.reflect.Field modifiers = java.lang.reflect.Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        field.set(null, newValue);
    }

    /** Helper to build a JsonObject with the required keys. */
    private JsonObject buildJsonObject(Map<String, Object> values) {
        JsonObject obj = new JsonObject();
        for (Map.Entry<String, Object> e : values.entrySet()) {
            obj.put(e.getKey(), e.getValue());
        }
        return obj;
    }

    @Test
    public void testIsObjectFinalReturnsTrue() {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        assertTrue("Factory should report object as final", factory.isObjectFinal());
    }

    @Test
    public void testNewInstanceUses7ArgConstructorWhenAvailable() throws Exception {
        // Prepare JSON map with all fields
        Map<String, Object> map = new HashMap<>();
        map.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.MyClass");
        map.put(StackTraceElementFactory.METHOD_NAME, "myMethod");
        map.put(StackTraceElementFactory.FILE_NAME, "MyClass.java");
        map.put(StackTraceElementFactory.LINE_NUMBER, 42);
        map.put(StackTraceElementFactory.CLASS_LOADER_NAME, "appClassLoader");
        map.put(StackTraceElementFactory.MODULE_NAME, "my.module");
        map.put(StackTraceElementFactory.MODULE_VERSION, "1.2.3");

        JsonObject json = buildJsonObject(map);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, (Resolver) null);

        assertTrue("Result must be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());

        // The 7‑arg constructor populates the extra fields; they may be null on older JDKs,
        // but on Java 9+ they are accessible via getters.
        assertEquals("appClassLoader", ste.getClassLoaderName());
        assertEquals("my.module", ste.getModuleName());
        assertEquals("1.2.3", ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceFallsBackTo4ArgWhen7ArgConstructorFails() throws Exception {
        // Replace constructor2 with a constructor that will throw an exception
        // (using the 4‑arg constructor but with a mismatched signature)
        Constructor<?> badConstructor = StackTraceElement.class.getDeclaredConstructor(
                String.class, String.class, String.class, int.class);
        setStaticFinalField("constructor2", badConstructor);

        // Ensure constructor1 is still the proper 4‑arg constructor
        // (no change needed; captured in @Before)

        Map<String, Object> map = new HashMap<>();
        map.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.FallbackClass");
        map.put(StackTraceElementFactory.METHOD_NAME, "fallbackMethod");
        map.put(StackTraceElementFactory.FILE_NAME, "FallbackClass.java");
        map.put(StackTraceElementFactory.LINE_NUMBER, 100);
        // Provide extra fields – they should be ignored by the 4‑arg path
        map.put(StackTraceElementFactory.CLASS_LOADER_NAME, "ignoredLoader");
        map.put(StackTraceElementFactory.MODULE_NAME, "ignoredModule");
        map.put(StackTraceElementFactory.MODULE_VERSION, "ignoredVersion");

        JsonObject json = buildJsonObject(map);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, (Resolver) null);

        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.FallbackClass", ste.getClassName());
        assertEquals("fallbackMethod", ste.getMethodName());
        assertEquals("FallbackClass.java", ste.getFileName());
        assertEquals(100, ste.getLineNumber());

        // Since the 4‑arg constructor was used, the extra fields are not set
        assertNull("classLoaderName should be null when 4‑arg constructor is used", ste.getClassLoaderName());
        assertNull("moduleName should be null when 4‑arg constructor is used", ste.getModuleName());
        assertNull("moduleVersion should be null when 4‑arg constructor is used", ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceFallsBackToDirectConstructionWhenBothConstructorsMissing() throws Exception {
        // Nullify both constructors
        setStaticFinalField("constructor1", null);
        setStaticFinalField("constructor2", null);

        Map<String, Object> map = new HashMap<>();
        map.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.DirectClass");
        map.put(StackTraceElementFactory.METHOD_NAME, "directMethod");
        map.put(StackTraceElementFactory.FILE_NAME, "DirectClass.java");
        // Intentionally omit LINE_NUMBER to test null handling
        map.put(StackTraceElementFactory.LINE_NUMBER, null);
        map.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loaderX");
        map.put(StackTraceElementFactory.MODULE_NAME, "moduleX");
        map.put(StackTraceElementFactory.MODULE_VERSION, "vX");

        JsonObject json = buildJsonObject(map);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, (Resolver) null);

        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.DirectClass", ste.getClassName());
        assertEquals("directMethod", ste.getMethodName());
        assertEquals("DirectClass.java", ste.getFileName());

        // When line number is null, the fallback constructor uses -1
        assertEquals(-1, ste.getLineNumber());

        // Direct construction does not set the extra fields either
        assertNull(ste.getClassLoaderName());
        assertNull(ste.getModuleName());
        assertNull(ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceHandlesNullLineNumberGracefully() throws Exception {
        // Ensure we are using the normal constructors (no tampering)
        Map<String, Object> map = new HashMap<>();
        map.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.NullLine");
        map.put(StackTraceElementFactory.METHOD_NAME, "nullLineMethod");
        map.put(StackTraceElementFactory.FILE_NAME, "NullLine.java");
        map.put(StackTraceElementFactory.LINE_NUMBER, null); // explicit null
        map.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loaderY");
        map.put(StackTraceElementFactory.MODULE_NAME, "moduleY");
        map.put(StackTraceElementFactory.MODULE_VERSION, "vY");

        JsonObject json = buildJsonObject(map);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, (Resolver) null);

        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.NullLine", ste.getClassName());
        assertEquals("nullLineMethod", ste.getMethodName());
        assertEquals("NullLine.java", ste.getFileName());
        // Null line number should become -1
        assertEquals(-1, ste.getLineNumber());
    }
}
