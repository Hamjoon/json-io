package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    private StackTraceElementFactory factory;
    private Constructor<?> originalCtor1;
    private Constructor<?> originalCtor2;

    @Before
    public void setUp() throws Exception {
        factory = new StackTraceElementFactory();

        // Preserve original static constructor references so we can restore them after each test
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        f1.setAccessible(true);
        originalCtor1 = (Constructor<?>) f1.get(null);

        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f2.setAccessible(true);
        originalCtor2 = (Constructor<?>) f2.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original static fields (important for test isolation)
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        f1.setAccessible(true);
        f1.set(null, originalCtor1);

        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f2.setAccessible(true);
        f2.set(null, originalCtor2);
    }

    /**
     * Verify that when the JDK provides the 7‑argument constructor, the factory uses it
     * and all supplied values (including class‑loader and module information) are present
     * on the resulting {@link StackTraceElement}.
     */
    @Test
    public void testNewInstanceUses7ArgConstructorWhenAvailable() {
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "com.example.MyClass");
        json.put(StackTraceElementFactory.METHOD_NAME, "myMethod");
        json.put(StackTraceElementFactory.FILE_NAME, "MyClass.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 42);
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, "appClassLoader");
        json.put(StackTraceElementFactory.MODULE_NAME, "my.module");
        json.put(StackTraceElementFactory.MODULE_VERSION, "1.2.3");

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(42, ste.getLineNumber());

        // The following getters exist only on JDK 9+. If they are not present the test will
        // simply skip the assertions (they return null on older JDKs).
        try {
            assertEquals("appClassLoader", ste.getClassLoaderName());
            assertEquals("my.module", ste.getModuleName());
            assertEquals("1.2.3", ste.getModuleVersion());
        } catch (NoSuchMethodError ignored) {
            // Running on a JDK where these methods do not exist – nothing to assert.
        }
    }

    /**
     * Simulate an environment where the 7‑arg constructor is unavailable.
     * The factory should fall back to the 4‑arg constructor.
     */
    @Test
    public void testNewInstanceFallsBackTo4ArgWhen7ArgConstructorMissing() throws Exception {
        // Force constructor2 to be null via reflection
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f2.setAccessible(true);
        f2.set(null, null);

        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "org.sample.TestClass");
        json.put(StackTraceElementFactory.METHOD_NAME, "testMethod");
        json.put(StackTraceElementFactory.FILE_NAME, "TestClass.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, 100);
        // Do *not* supply class‑loader / module fields – they are irrelevant for the 4‑arg path
        json.put(StackTraceElementFactory.CLASS_LOADER_NAME, null);
        json.put(StackTraceElementFactory.MODULE_NAME, null);
        json.put(StackTraceElementFactory.MODULE_VERSION, null);

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("org.sample.TestClass", ste.getClassName());
        assertEquals("testMethod", ste.getMethodName());
        assertEquals("TestClass.java", ste.getFileName());
        assertEquals(100, ste.getLineNumber());

        // Since we used the 4‑arg constructor, the extra module information should be null
        try {
            assertNull(ste.getClassLoaderName());
            assertNull(ste.getModuleName());
            assertNull(ste.getModuleVersion());
        } catch (NoSuchMethodError ignored) {
            // JDK without those getters – nothing to check.
        }
    }

    /**
     * When the JSON does not contain a line number the factory should use -1
     * (the value that StackTraceElement uses for “unknown line”).
     */
    @Test
    public void testNewInstanceHandlesMissingLineNumber() {
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "missing.Line");
        json.put(StackTraceElementFactory.METHOD_NAME, "method");
        json.put(StackTraceElementFactory.FILE_NAME, "Missing.java");
        // Intentionally omit LINE_NUMBER

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("missing.Line", ste.getClassName());
        assertEquals("method", ste.getMethodName());
        assertEquals("Missing.java", ste.getFileName());
        assertEquals(-1, ste.getLineNumber());
    }

    /**
     * The factory declares that the objects it creates are final.
     */
    @Test
    public void testIsObjectFinalReturnsTrue() {
        assertTrue("Factory should report objects as final", factory.isObjectFinal());
    }

    /**
     * Providing a non‑numeric value for {@code lineNumber} should result in a
     * {@link ClassCastException} because the implementation casts the value to {@link Number}.
     */
    @Test(expected = ClassCastException.class)
    public void testNewInstanceThrowsWhenLineNumberNotNumber() {
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "bad.Line");
        json.put(StackTraceElementFactory.METHOD_NAME, "method");
        json.put(StackTraceElementFactory.FILE_NAME, "Bad.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, "not-a-number"); // wrong type

        // The exception is expected to propagate out of newInstance
        factory.newInstance(StackTraceElement.class, json, null);
    }
}
