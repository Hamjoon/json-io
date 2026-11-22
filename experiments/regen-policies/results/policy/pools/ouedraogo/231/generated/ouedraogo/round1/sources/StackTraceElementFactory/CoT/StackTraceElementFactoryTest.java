package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    /** Minimal concrete Resolver required for the tests. */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);
        }
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return null; }
    }

    /** Helper to create a JsonObject with the required keys. */
    private JsonObject makeJson(String declaringClass,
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

    /** 1. Basic test – all fields supplied, expect a StackTraceElement built via the 7‑arg constructor (if present). */
    @Test
    public void testNewInstance_AllFieldsPresent() {
        String declaringClass = "com.example.MyClass";
        String methodName = "myMethod";
        String fileName = "MyClass.java";
        Integer lineNumber = 42;
        String classLoaderName = "app";
        String moduleName = "my.module";
        String moduleVersion = "1.2.3";

        JsonObject json = makeJson(declaringClass, methodName, fileName, lineNumber,
                                   classLoaderName, moduleName, moduleVersion);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, new DummyResolver());

        assertEquals(declaringClass, element.getClassName());
        assertEquals(methodName, element.getMethodName());
        assertEquals(fileName, element.getFileName());
        assertEquals(lineNumber.intValue(), element.getLineNumber());

        // JDK 9+ provides getters for the new fields; they may be null on older runtimes.
        try {
            assertEquals(classLoaderName, element.getClassLoaderName());
            assertEquals(moduleName, element.getModuleName());
            assertEquals(moduleVersion, element.getModuleVersion());
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // Running on a JDK that does not expose the new getters – nothing to assert.
        }
    }

    /** 2. When the lineNumber entry is missing (null), the factory should use –1 as the fallback line number. */
    @Test
    public void testNewInstance_NullLineNumberUsesMinusOne() {
        JsonObject json = makeJson("com.example.EmptyLine", "run", "EmptyLine.java",
                                   null, null, null, null);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, new DummyResolver());

        assertEquals(-1, element.getLineNumber());
        assertEquals("com.example.EmptyLine", element.getClassName());
        assertEquals("run", element.getMethodName());
        assertEquals("EmptyLine.java", element.getFileName());
    }

    /** 3. When optional JDK‑9 fields are null, the created element must still be valid. */
    @Test
    public void testNewInstance_OptionalFieldsNull() {
        JsonObject json = makeJson("com.example.Optional", "opt", "Optional.java",
                                   10, null, null, null);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, new DummyResolver());

        assertEquals("com.example.Optional", element.getClassName());
        assertEquals("opt", element.getMethodName());
        assertEquals("Optional.java", element.getFileName());
        assertEquals(10, element.getLineNumber());

        // Optional fields should be null (or empty) – verify via reflection to avoid compilation errors on older JDKs.
        try {
            assertNull(element.getClassLoaderName());
            assertNull(element.getModuleName());
            assertNull(element.getModuleVersion());
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // Not available on the running JDK – acceptable.
        }
    }

    /** 4. Simulate an environment where the 7‑arg constructor is unavailable (e.g., pre‑JDK 9).  
     *  We achieve this by temporarily setting the private static field `constructor2` to null. */
    @Test
    public void testNewInstance_FallbackToFourArgConstructorWhenSevenArgMissing() throws Exception {
        // Save original constructor2 value
        Field ctor2Field = StackTraceElementFactory.class.getDeclaredField("constructor2");
        ctor2Field.setAccessible(true);
        Constructor<?> originalCtor2 = (Constructor<?>) ctor2Field.get(null);

        // Force constructor2 to be null
        ctor2Field.set(null, null);
        try {
            JsonObject json = makeJson("com.example.Fallback", "fallbackMethod", "Fallback.java",
                                       123, "loader", "mod", "v1");

            StackTraceElementFactory factory = new StackTraceElementFactory();
            StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, new DummyResolver());

            // Verify that the element was still created correctly using the 4‑arg constructor.
            assertEquals("com.example.Fallback", element.getClassName());
            assertEquals("fallbackMethod", element.getMethodName());
            assertEquals("Fallback.java", element.getFileName());
            assertEquals(123, element.getLineNumber());

            // The 7‑arg specific fields should be null because the 4‑arg constructor does not set them.
            try {
                assertNull(element.getClassLoaderName());
                assertNull(element.getModuleName());
                assertNull(element.getModuleVersion());
            } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
                // Not available – ignore.
            }
        } finally {
            // Restore original value to avoid side‑effects on other tests.
            ctor2Field.set(null, originalCtor2);
        }
    }

    /** 5. If the required `declaringClass` field is null, the factory should ultimately throw a
     *  NullPointerException (the underlying StackTraceElement constructor validates this). */
    @Test(expected = NullPointerException.class)
    public void testNewInstance_NullDeclaringClassThrowsNPE() {
        JsonObject json = makeJson(null, "method", "File.java", 1, null, null, null);
        StackTraceElementFactory factory = new StackTraceElementFactory();
        // The call is expected to propagate the NPE.
        factory.newInstance(StackTraceElement.class, json, new DummyResolver());
    }

    /** 6. Verify that `isObjectFinal` always returns true. */
    @Test
    public void testIsObjectFinal() {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        assertTrue(factory.isObjectFinal());
    }

    /** 7. Ensure that the factory gracefully handles a completely empty JsonObject
     *  (all values missing). Expected behaviour: lineNumber becomes –1 and other
     *  string fields are null, which leads to a NullPointerException from the
     *  StackTraceElement constructor. This test confirms the exception path. */
    @Test(expected = NullPointerException.class)
    public void testNewInstance_EmptyJsonObjectThrowsNPE() {
        JsonObject empty = new JsonObject(); // no entries
        StackTraceElementFactory factory = new StackTraceElementFactory();
        factory.newInstance(StackTraceElement.class, empty, new DummyResolver());
    }
}
