package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    /** A minimal concrete Resolver implementation – all abstract methods are no‑ops because the
     *  factory under test does not invoke them. */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) { }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { }

        @Override
        protected void traverseArray(JsonObject jsonObj) { }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) { }
    }

    /** Helper to create a JsonObject populated with the required keys. */
    private JsonObject makeJson(String declaringClass,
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

    /** Verify that when the 7‑argument constructor (constructor2) is available the factory uses it. */
    @Test
    public void testNewInstanceUsesConstructor2() throws Exception {
        // sanity check – on JDK 17+ constructor2 should be non‑null
        Field ctor2Field = StackTraceElementFactory.class.getDeclaredField("constructor2");
        ctor2Field.setAccessible(true);
        Constructor<?> ctor2 = (Constructor<?>) ctor2Field.get(null);
        assertNotNull("constructor2 should be present on this JVM", ctor2);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        JsonObject json = makeJson(
                "com.example.MyClass",
                "myMethod",
                "MyClass.java",
                42,
                "appClassLoader",
                "my.module",
                "1.0.0");

        Object result = factory.newInstance(StackTraceElement.class, json, new DummyResolver());
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // Verify the fields that are observable via the public API
        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());
    }

    /** Force constructor2 to be null and verify that the factory falls back to the 4‑argument constructor. */
    @Test
    public void testNewInstanceFallsBackToConstructor1() throws Exception {
        // Temporarily null out constructor2 using reflection
        Field ctor2Field = StackTraceElementFactory.class.getDeclaredField("constructor2");
        ctor2Field.setAccessible(true);
        Constructor<?> originalCtor2 = (Constructor<?>) ctor2Field.get(null);
        try {
            ctor2Field.set(null, null); // static field

            // Ensure constructor1 is still present
            Field ctor1Field = StackTraceElementFactory.class.getDeclaredField("constructor1");
            ctor1Field.setAccessible(true);
            assertNotNull("constructor1 must be present for this test", ctor1Field.get(null));

            StackTraceElementFactory factory = new StackTraceElementFactory();
            JsonObject json = makeJson(
                    "org.sample.TestClass",
                    "testMethod",
                    "TestClass.java",
                    100,
                    "loaderX",
                    "moduleX",
                    "2.3");

            Object result = factory.newInstance(StackTraceElement.class, json, new DummyResolver());
            assertTrue(result instanceof StackTraceElement);
            StackTraceElement ste = (StackTraceElement) result;

            assertEquals("org.sample.TestClass", ste.getClassName());
            assertEquals("testMethod", ste.getMethodName());
            assertEquals("TestClass.java", ste.getFileName());
            assertEquals(100, ste.getLineNumber());
        } finally {
            // Restore original value to avoid side‑effects for other tests
            ctor2Field.set(null, originalCtor2);
        }
    }

    /** Null both reflective constructors to force the factory to use the direct StackTraceElement constructor. */
    @Test
    public void testNewInstanceUsesDirectConstructorWhenReflectionFails() throws Exception {
        // Save original constructors
        Field ctor1Field = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field ctor2Field = StackTraceElementFactory.class.getDeclaredField("constructor2");
        ctor1Field.setAccessible(true);
        ctor2Field.setAccessible(true);
        Constructor<?> originalCtor1 = (Constructor<?>) ctor1Field.get(null);
        Constructor<?> originalCtor2 = (Constructor<?>) ctor2Field.get(null);

        try {
            // Null both
            ctor1Field.set(null, null);
            ctor2Field.set(null, null);

            StackTraceElementFactory factory = new StackTraceElementFactory();
            JsonObject json = makeJson(
                    "net.sample.Foo",
                    "bar",
                    "Foo.java",
                    7,
                    null,
                    null,
                    null);

            Object result = factory.newInstance(StackTraceElement.class, json, new DummyResolver());
            assertTrue(result instanceof StackTraceElement);
            StackTraceElement ste = (StackTraceElement) result;

            assertEquals("net.sample.Foo", ste.getClassName());
            assertEquals("bar", ste.getMethodName());
            assertEquals("Foo.java", ste.getFileName());
            assertEquals(7, ste.getLineNumber());
        } finally {
            // Restore originals
            ctor1Field.set(null, originalCtor1);
            ctor2Field.set(null, originalCtor2);
        }
    }

    /** Verify that the factory reports the created object as final. */
    @Test
    public void testIsObjectFinal() {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        assertTrue("Factory should report objects as final", factory.isObjectFinal());
    }
}
