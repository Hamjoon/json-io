package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StackTraceElementFactoryTest {

    // ----------------------------------------------------------------------
    // 1.  Public methods of StackTraceElementFactory (extracted)
    // ----------------------------------------------------------------------
    // public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
    // public boolean isObjectFinal()

    private StackTraceElementFactory factory;
    private Resolver mockResolver;

    // Keep original constructor references so we can restore them after tests that
    // manipulate the private static fields.
    private Constructor<?> originalConstructor1;
    private Constructor<?> originalConstructor2;

    @Before
    public void setUp() throws Exception {
        factory = new StackTraceElementFactory();
        mockResolver = Mockito.mock(Resolver.class);

        // Save original constructor references
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        f1.setAccessible(true);
        originalConstructor1 = (Constructor<?>) f1.get(null);

        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f2.setAccessible(true);
        originalConstructor2 = (Constructor<?>) f2.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original static constructor references so other tests are not polluted
        setStaticConstructor("constructor1", originalConstructor1);
        setStaticConstructor("constructor2", originalConstructor2);
    }

    // ----------------------------------------------------------------------
    // Helper utilities
    // ----------------------------------------------------------------------
    private JsonObject jsonObject(Map<String, Object> map) {
        JsonObject obj = new JsonObject();
        obj.putAll(map);
        return obj;
    }

    private void setStaticConstructor(String fieldName, Constructor<?> value) throws Exception {
        Field f = StackTraceElementFactory.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(null, value);
    }

    // ----------------------------------------------------------------------
    // 2.  Basic test cases
    // ----------------------------------------------------------------------
    @Test
    public void testIsObjectFinalReturnsTrue() {
        assertTrue("Factory should report object final", factory.isObjectFinal());
    }

    @Test
    public void testNewInstanceUses7ArgConstructorWhenAvailable() {
        // Prepare JSON map with all fields
        Map<String, Object> data = new HashMap<>();
        data.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.MyClass");
        data.put(StackTraceElementFactory.METHOD_NAME, "myMethod");
        data.put(StackTraceElementFactory.FILE_NAME, "MyClass.java");
        data.put(StackTraceElementFactory.LINE_NUMBER, 42);
        data.put(StackTraceElementFactory.CLASS_LOADER_NAME, "appClassLoader");
        data.put(StackTraceElementFactory.MODULE_NAME, "my.module");
        data.put(StackTraceElementFactory.MODULE_VERSION, "1.2.3");

        JsonObject json = jsonObject(data);

        Object result = factory.newInstance(StackTraceElement.class, json, mockResolver);
        assertNotNull(result);
        assertTrue(result instanceof StackTraceElement);

        StackTraceElement ste = (StackTraceElement) result;
        assertThat(ste.getClassName(), is("com.example.MyClass"));
        assertThat(ste.getMethodName(), is("myMethod"));
        assertThat(ste.getFileName(), is("MyClass.java"));
        assertThat(ste.getLineNumber(), is(42));

        // The 9+ specific getters may return null if the runtime JDK does not expose them,
        // but they should not throw exceptions.
        try {
            assertThat(ste.getClassLoaderName(), is("appClassLoader"));
            assertThat(ste.getModuleName(), is("my.module"));
            assertThat(ste.getModuleVersion(), is("1.2.3"));
        } catch (NoSuchMethodError e) {
            // Running on a pre‑9 JDK – the test is still valid because the constructor
            // fallback will have been used and the above getters simply do not exist.
        }
    }

    // ----------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests
    // ----------------------------------------------------------------------
    @Test
    public void testNewInstanceFallsBackTo4ArgWhen7ArgConstructorMissing() throws Exception {
        // Simulate a JDK that does NOT have the 7‑arg constructor
        setStaticConstructor("constructor2", null);

        Map<String, Object> data = new HashMap<>();
        data.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.Foo");
        data.put(StackTraceElementFactory.METHOD_NAME, "bar");
        data.put(StackTraceElementFactory.FILE_NAME, "Foo.java");
        data.put(StackTraceElementFactory.LINE_NUMBER, 100);
        // extra fields are present but should be ignored by the 4‑arg path
        data.put(StackTraceElementFactory.CLASS_LOADER_NAME, "ignored");
        data.put(StackTraceElementFactory.MODULE_NAME, "ignored");
        data.put(StackTraceElementFactory.MODULE_VERSION, "ignored");

        JsonObject json = jsonObject(data);

        Object result = factory.newInstance(StackTraceElement.class, json, mockResolver);
        assertNotNull(result);
        assertTrue(result instanceof StackTraceElement);

        StackTraceElement ste = (StackTraceElement) result;
        assertThat(ste.getClassName(), is("com.example.Foo"));
        assertThat(ste.getMethodName(), is("bar"));
        assertThat(ste.getFileName(), is("Foo.java"));
        assertThat(ste.getLineNumber(), is(100));

        // The 9+ specific fields should be null because the 4‑arg constructor does not set them
        try {
            assertNull(ste.getClassLoaderName());
            assertNull(ste.getModuleName());
            assertNull(ste.getModuleVersion());
        } catch (NoSuchMethodError ignored) {
        }
    }

    @Test
    public void testNewInstanceFallsBackToDirectConstructorWhenBothReflectionConstructorsFail() throws Exception {
        // Force both cached constructors to be null to force the direct‑new path
        setStaticConstructor("constructor1", null);
        setStaticConstructor("constructor2", null);

        Map<String, Object> data = new HashMap<>();
        data.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.Direct");
        data.put(StackTraceElementFactory.METHOD_NAME, "run");
        data.put(StackTraceElementFactory.FILE_NAME, "Direct.java");
        // Omit LINE_NUMBER to trigger the -1 fallback
        data.put(StackTraceElementFactory.LINE_NUMBER, null);
        data.put(StackTraceElementFactory.CLASS_LOADER_NAME, "ignored");
        data.put(StackTraceElementFactory.MODULE_NAME, "ignored");
        data.put(StackTraceElementFactory.MODULE_VERSION, "ignored");

        JsonObject json = jsonObject(data);

        Object result = factory.newInstance(StackTraceElement.class, json, mockResolver);
        assertNotNull(result);
        assertTrue(result instanceof StackTraceElement);

        StackTraceElement ste = (StackTraceElement) result;
        assertThat(ste.getClassName(), is("com.example.Direct"));
        assertThat(ste.getMethodName(), is("run"));
        assertThat(ste.getFileName(), is("Direct.java"));
        // line number should be -1 because the JSON value was null
        assertThat(ste.getLineNumber(), is(-1));
    }

    @Test
    public void testNewInstanceHandlesNullLineNumberWithAvailableConstructors() throws Exception {
        // Keep the real constructors (they exist on modern JDKs) but give a null line number.
        // The reflection call will throw NPE which is swallowed, so the fallback path is used.
        Map<String, Object> data = new HashMap<>();
        data.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.NullLine");
        data.put(StackTraceElementFactory.METHOD_NAME, "doIt");
        data.put(StackTraceElementFactory.FILE_NAME, "NullLine.java");
        data.put(StackTraceElementFactory.LINE_NUMBER, null);
        data.put(StackTraceElementFactory.CLASS_LOADER_NAME, "cl");
        data.put(StackTraceElementFactory.MODULE_NAME, "mod");
        data.put(StackTraceElementFactory.MODULE_VERSION, "v");

        JsonObject json = jsonObject(data);

        Object result = factory.newInstance(StackTraceElement.class, json, mockResolver);
        assertNotNull(result);
        assertTrue(result instanceof StackTraceElement);

        StackTraceElement ste = (StackTraceElement) result;
        assertThat(ste.getClassName(), is("com.example.NullLine"));
        assertThat(ste.getMethodName(), is("doIt"));
        assertThat(ste.getFileName(), is("NullLine.java"));
        // Expected fallback line number
        assertThat(ste.getLineNumber(), is(-1));
    }

    // ----------------------------------------------------------------------
    // 4.  Verification of method signatures (compile‑time safety)
    // ----------------------------------------------------------------------
    // The following dummy methods are never executed; they simply ensure that the
    // signatures we listed match the real ones. If the signatures change, the code
    // will fail to compile.
    @SuppressWarnings("unused")
    private void compileTimeSignatureCheck() {
        StackTraceElementFactory f = new StackTraceElementFactory();
        JsonObject jo = new JsonObject();
        Resolver r = mockResolver;

        // newInstance must accept (Class<?>, JsonObject, Resolver) and return Object
        Object o = f.newInstance(StackTraceElement.class, jo, r);
        assertNotNull(o);

        // isObjectFinal returns boolean
        boolean b = f.isObjectFinal();
        assertTrue(b || !b);
    }
}
