package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    private static final StackTraceElementFactory FACTORY = new StackTraceElementFactory();

    /**
     * Helper to create a JsonObject populated with the given key/value pairs.
     */
    private JsonObject json(Object... keyValues) {
        JsonObject obj = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) {
            obj.put(keyValues[i], keyValues[i + 1]);
        }
        return obj;
    }

    /**
     * Basic happy‑path test – all fields are present and lineNumber is a valid Number.
     * The created StackTraceElement should contain the same values.
     */
    @Test
    public void testNewInstance_AllFieldsPresent() {
        JsonObject jObj = json(
                StackTraceElementFactory.DECLARING_CLASS, "com.example.MyClass",
                StackTraceElementFactory.METHOD_NAME, "myMethod",
                StackTraceElementFactory.FILE_NAME, "MyClass.java",
                StackTraceElementFactory.LINE_NUMBER, 123,
                StackTraceElementFactory.CLASS_LOADER_NAME, "appLoader",
                StackTraceElementFactory.MODULE_NAME, "my.module",
                StackTraceElementFactory.MODULE_VERSION, "1.0"
        );

        Object result = FACTORY.newInstance(StackTraceElement.class, jObj, null);
        assertTrue("Result must be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(123, ste.getLineNumber());

        // The JDK 9+ getters may be null on older runtimes; verify via reflection if they exist.
        try {
            assertEquals("appLoader", (String) StackTraceElement.class
                    .getMethod("getClassLoaderName").invoke(ste));
            assertEquals("my.module", (String) StackTraceElement.class
                    .getMethod("getModuleName").invoke(ste));
            assertEquals("1.0", (String) StackTraceElement.class
                    .getMethod("getModuleVersion").invoke(ste));
        } catch (NoSuchMethodException ignored) {
            // Running on a pre‑JDK9 runtime – the extra fields are not available; this is acceptable.
        } catch (Exception e) {
            fail("Unexpected exception when invoking JDK‑9 getters: " + e);
        }
    }

    /**
     * Edge case – the JSON map does **not** contain a lineNumber entry.
     * The factory should fall back to the constructor that does not use the 7‑arg
     * version (or to the manual fallback) and produce a StackTraceElement with
     * lineNumber = -1.
     */
    @Test
    public void testNewInstance_MissingLineNumber() {
        JsonObject jObj = json(
                StackTraceElementFactory.DECLARING_CLASS, "com.example.NoLine",
                StackTraceElementFactory.METHOD_NAME, "run",
                StackTraceElementFactory.FILE_NAME, "NoLine.java"
                // LINE_NUMBER deliberately omitted
        );

        Object result = FACTORY.newInstance(StackTraceElement.class, jObj, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.NoLine", ste.getClassName());
        assertEquals("run", ste.getMethodName());
        assertEquals("NoLine.java", ste.getFileName());
        assertEquals(-1, ste.getLineNumber());
    }

    /**
     * Edge case – the JSON map contains a non‑numeric value for LINE_NUMBER.
     * The factory casts the value to {@link Number}, so a {@link ClassCastException}
     * must be thrown.
     */
    @Test(expected = ClassCastException.class)
    public void testNewInstance_InvalidLineNumberType() {
        JsonObject jObj = json(
                StackTraceElementFactory.DECLARING_CLASS, "com.example.Bad",
                StackTraceElementFactory.METHOD_NAME, "badMethod",
                StackTraceElementFactory.FILE_NAME, "Bad.java",
                StackTraceElementFactory.LINE_NUMBER, "not-a-number"
        );

        // The call is expected to throw ClassCastException before it can return.
        FACTORY.newInstance(StackTraceElement.class, jObj, null);
    }

    /**
     * Verify that {@code isObjectFinal()} always returns {@code true}.
     */
    @Test
    public void testIsObjectFinal() {
        assertTrue("Factory should report object as final", FACTORY.isObjectFinal());
    }
}
