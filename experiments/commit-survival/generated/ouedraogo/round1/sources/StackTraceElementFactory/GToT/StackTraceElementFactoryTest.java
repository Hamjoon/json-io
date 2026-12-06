package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StackTraceElementFactoryTest {

    /**
     * Public methods of {@link StackTraceElementFactory}
     *
     * 1. Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     * 2. boolean isObjectFinal()
     *
     * The tests below cover normal behaviour, edge‑cases and the fallback paths
     * used when the reflective constructors are unavailable.
     */

    /** Helper to build a JsonObject with the required keys */
    private JsonObject buildJson(String declaringClass,
                                 String methodName,
                                 String fileName,
                                 Number lineNumber,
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

    /** --------------------------------------------------------------------- *
     *  BASIC FUNCTIONALITY TESTS
     *  --------------------------------------------------------------------- */

    @Test
    public void testNewInstanceCreatesCorrectStackTraceElement_usingConstructor2() {
        // All fields are supplied – on JDK 17+ constructor2 is available.
        JsonObject json = buildJson(
                "com.example.MyClass",
                "myMethod",
                "MyClass.java",
                123,
                "appClassLoader",
                "my.module",
                "1.0.0");

        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // Verify that every property round‑trips correctly.
        assertThat(ste.getClassName(), is("com.example.MyClass"));
        assertThat(ste.getMethodName(), is("myMethod"));
        assertThat(ste.getFileName(), is("MyClass.java"));
        assertThat(ste.getLineNumber(), is(123));
        // Java 9+ adds these getters; they return null when the data is not present.
        assertThat(ste.getClassLoaderName(), is("appClassLoader"));
        assertThat(ste.getModuleName(), is("my.module"));
        assertThat(ste.getModuleVersion(), is("1.0.0"));
    }

    @Test
    public void testNewInstanceCreatesCorrectStackTraceElement_usingConstructor1WhenConstructor2IsUnavailable() throws Exception {
        // Simulate an environment where constructor2 is not usable.
        // We set the static field StackTraceElementFactory.constructor2 to null via reflection.
        Field ctor2Field = StackTraceElementFactory.class.getDeclaredField("constructor2");
        ctor2Field.setAccessible(true);
        Constructor<?> originalCtor2 = (Constructor<?>) ctor2Field.get(null);
        try {
            ctor2Field.set(null, null); // make constructor2 appear absent

            JsonObject json = buildJson(
                    "com.example.OtherClass",
                    "otherMethod",
                    "OtherClass.java",
                    42,
                    null,               // classLoaderName not supplied
                    null,               // moduleName not supplied
                    null);              // moduleVersion not supplied

            StackTraceElementFactory factory = new StackTraceElementFactory();
            Object result = factory.newInstance(StackTraceElement.class, json, null);
            assertTrue(result instanceof StackTraceElement);
            StackTraceElement ste = (StackTraceElement) result;

            assertThat(ste.getClassName(), is("com.example.OtherClass"));
            assertThat(ste.getMethodName(), is("otherMethod"));
            assertThat(ste.getFileName(), is("OtherClass.java"));
            assertThat(ste.getLineNumber(), is(42));
            // When constructor2 is not used these newer fields are null.
            assertNull(ste.getClassLoaderName());
            assertNull(ste.getModuleName());
            assertNull(ste.getModuleVersion());
        } finally {
            // Restore original value to avoid side effects on other tests.
            ctor2Field.set(null, originalCtor2);
        }
    }

    @Test
    public void testNewInstanceFallsBackToDirectConstructorWhenBothReflectiveConstructorsFail() throws Exception {
        // Force both reflective constructors to be null, forcing the fallback path.
        Field ctor1Field = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field ctor2Field = StackTraceElementFactory.class.getDeclaredField("constructor2");
        ctor1Field.setAccessible(true);
        ctor2Field.setAccessible(true);
        Constructor<?> originalCtor1 = (Constructor<?>) ctor1Field.get(null);
        Constructor<?> originalCtor2 = (Constructor<?>) ctor2Field.get(null);
        try {
            ctor1Field.set(null, null);
            ctor2Field.set(null, null);

            JsonObject json = buildJson(
                    "com.example.FallbackClass",
                    "fallbackMethod",
                    "Fallback.java",
                    7,
                    "fallbackLoader",
                    "fallback.module",
                    "9.9");

            StackTraceElementFactory factory = new StackTraceElementFactory();
            Object result = factory.newInstance(StackTraceElement.class, json, null);
            assertTrue(result instanceof StackTraceElement);
            StackTraceElement ste = (StackTraceElement) result;

            // Direct constructor does not know about the module fields → they are ignored.
            assertThat(ste.getClassName(), is("com.example.FallbackClass"));
            assertThat(ste.getMethodName(), is("fallbackMethod"));
            assertThat(ste.getFileName(), is("Fallback.java"));
            assertThat(ste.getLineNumber(), is(7));
            assertNull(ste.getClassLoaderName());
            assertNull(ste.getModuleName());
            assertNull(ste.getModuleVersion());
        } finally {
            // Restore original constructors.
            ctor1Field.set(null, originalCtor1);
            ctor2Field.set(null, originalCtor2);
        }
    }

    @Test
    public void testIsObjectFinalReturnsTrue() {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        assertTrue(factory.isObjectFinal());
    }

    /** --------------------------------------------------------------------- *
     *  EDGE‑CASE / EXCEPTION TESTS
     *  --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testNewInstanceThrowsNPEWhenLineNumberIsMissing() {
        // LINE_NUMBER is mandatory for the current implementation.
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "a.b.C");
        json.put(StackTraceElementFactory.METHOD_NAME, "m");
        json.put(StackTraceElementFactory.FILE_NAME, "C.java");
        // lineNumber omitted → cast to Number yields null → intValue() throws NPE
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "loader");
        json.put(StackTraceElementFactory.MODULE_NAME, "mod");
        json.put(StackTraceElementFactory.MODULE_VERSION, "v");

        StackTraceElementFactory factory = new StackTraceElementFactory();
        factory.newInstance(StackTraceElement.class, json, null);
    }

    @Test
    public void testNewInstanceHandlesNegativeLineNumber() {
        JsonObject json = buildJson(
                "com.example.NegativeLine",
                "negMethod",
                "Neg.java",
                -10,                     // negative line number is legal for StackTraceElement
                null,
                null,
                null);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement ste = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        assertThat(ste.getLineNumber(), is(-10));
    }

    @Test
    public void testNewInstanceHandlesNullOptionalFieldsGracefully() {
        // Only the required fields are supplied; optional fields are null.
        JsonObject json = buildJson(
                "com.example.OptionalNulls",
                "optMethod",
                "Opt.java",
                55,
                null,
                null,
                null);

        StackTraceElementFactory factory = new StackTraceElementFactory();
        StackTraceElement ste = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        assertThat(ste.getClassName(), is("com.example.OptionalNulls"));
        assertThat(ste.getMethodName(), is("optMethod"));
        assertThat(ste.getFileName(), is("Opt.java"));
        assertThat(ste.getLineNumber(), is(55));
        // The newer fields should be null because they were not provided.
        assertNull(ste.getClassLoaderName());
        assertNull(ste.getModuleName());
        assertNull(ste.getModuleVersion());
    }

    /** --------------------------------------------------------------------- *
     *  Utility / Clean‑up
     *  --------------------------------------------------------------------- */
    // No additional utilities required – all tests use real objects and the
    // public API only.
}
