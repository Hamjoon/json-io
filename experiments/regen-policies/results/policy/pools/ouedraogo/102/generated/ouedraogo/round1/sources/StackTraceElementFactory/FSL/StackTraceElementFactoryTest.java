package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    /**
     * Minimal concrete Resolver implementation – the factory does not use any of the
     * Resolver functionality, so the abstract methods can be no‑ops.
     */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
            // no‑op
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }

        @Override
        protected void cleanup() {
            // no‑op
        }
    }

    @Test
    public void testNewInstanceUses7ArgConstructorWithAllFields() {
        // Build a JsonObject containing every field the factory knows about.
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.MyClass");
        json.put(StackTraceElementFactory.METHOD_NAME, "myMethod");
        json.put(StackTraceElementFactory.FILE_NAME, "MyClass.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 42);
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "appClassLoader");
        json.put(StackTraceElementFactory.MODULE_NAME, "my.module");
        json.put(StackTraceElementFactory.MODULE_VERSION, "1.2.3");

        StackTraceElementFactory factory = new StackTraceElementFactory();
        DummyResolver resolver = new DummyResolver();

        Object result = factory.newInstance(StackTraceElement.class, json, resolver);
        assertTrue("Result must be a StackTraceElement", result instanceof StackTraceElement);

        StackTraceElement element = (StackTraceElement) result;

        // Verify the 7‑arg constructor populated all fields.
        assertEquals("com.example.MyClass", element.getClassName());
        assertEquals("myMethod", element.getMethodName());
        assertEquals("MyClass.java", element.getFileName());
        assertEquals(42, element.getLineNumber());

        // JDK 9+ adds these accessors; they return the values passed to the 7‑arg ctor.
        assertEquals("appClassLoader", element.getClassLoaderName());
        assertEquals("my.module", element.getModuleName());
        assertEquals("1.2.3", element.getModuleVersion());
    }

    @Test
    public void testNewInstanceWithMissingOptionalFieldsFallsBackToNulls() {
        // Only the mandatory fields are supplied; optional fields are omitted (null).
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "org.sample.TestClass");
        json.put(StackTraceElementFactory.METHOD_NAME, "testMethod");
        json.put(StackTraceElementFactory.FILE_NAME, "TestClass.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 100);
        // optional fields are deliberately left out

        StackTraceElementFactory factory = new StackTraceElementFactory();
        DummyResolver resolver = new DummyResolver();

        Object result = factory.newInstance(StackTraceElement.class, json, resolver);
        assertTrue("Result must be a StackTraceElement", result instanceof StackTraceElement);

        StackTraceElement element = (StackTraceElement) result;

        // Verify mandatory fields.
        assertEquals("org.sample.TestClass", element.getClassName());
        assertEquals("testMethod", element.getMethodName());
        assertEquals("TestClass.java", element.getFileName());
        assertEquals(100, element.getLineNumber());

        // Optional fields should be null because the 7‑arg constructor receives null arguments.
        // The JDK accessor methods return null in that case.
        assertNull("classLoaderName should be null when not provided", element.getClassLoaderName());
        assertNull("moduleName should be null when not provided", element.getModuleName());
        assertNull("moduleVersion should be null when not provided", element.getModuleVersion());
    }

    @Test
    public void testIsObjectFinalReturnsTrue() {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        assertTrue("Factory should report object as final", factory.isObjectFinal());
    }
}
