package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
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
    private Constructor<?> originalCtor1;
    private Constructor<?> originalCtor2;

    @Before
    public void setUp() throws Exception {
        factory = new StackTraceElementFactory();

        // Save original static constructor references
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        originalCtor1 = (Constructor<?>) f1.get(null);
        originalCtor2 = (Constructor<?>) f2.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original static constructor references
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);

        setStaticFinalField(f1, originalCtor1);
        setStaticFinalField(f2, originalCtor2);
    }

    /**
     * Helper that removes the {@code final} modifier from a {@link Field} and writes a new value.
     */
    private static void setStaticFinalField(Field field, Object newValue) throws Exception {
        // Remove final modifier
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        field.set(null, newValue);
    }

    /**
     * Minimal concrete Resolver – the tests never invoke any of its abstract behaviour.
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
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }
    }

    /**
     * Helper to build a JsonObject populated with the required keys.
     */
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

    @Test
    public void testNewInstanceUses7ArgConstructor() {
        // Arrange – all fields supplied, using the real 7‑arg constructor (present on JDK 9+)
        JsonObject json = buildJson(
                "com.example.Foo",
                "barMethod",
                "Foo.java",
                123,
                "appClassLoader",
                "my.module",
                "1.0.0"
        );

        // Act
        Object result = factory.newInstance(StackTraceElement.class, json, new DummyResolver());

        // Assert
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.Foo", ste.getClassName());
        assertEquals("barMethod", ste.getMethodName());
        assertEquals("Foo.java", ste.getFileName());
        assertEquals(123, ste.getLineNumber());

        // The 7‑arg constructor populates the extra fields – they are available via the new API
        // (these methods exist on JDK 9+)
        assertEquals("appClassLoader", ste.getClassLoaderName());
        assertEquals("my.module", ste.getModuleName());
        assertEquals("1.0.0", ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceFallsBackTo4ArgWhen7ArgMissing() throws Exception {
        // Simulate a JDK that does NOT have the 7‑arg constructor
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f2.setAccessible(true);
        setStaticFinalField(f2, null); // make constructor2 == null

        // Arrange – normal JSON
        JsonObject json = buildJson(
                "com.example.Bar",
                "doWork",
                "Bar.java",
                45,
                "loaderX",
                "modX",
                "vX"
        );

        // Act
        Object result = factory.newInstance(StackTraceElement.class, json, new DummyResolver());

        // Assert
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // Values come from the 4‑arg constructor, extra fields are *not* set (they default to null)
        assertEquals("com.example.Bar", ste.getClassName());
        assertEquals("doWork", ste.getMethodName());
        assertEquals("Bar.java", ste.getFileName());
        assertEquals(45, ste.getLineNumber());

        // These extra getters are still present but return null when the 7‑arg ctor was not used
        assertNull(ste.getClassLoaderName());
        assertNull(ste.getModuleName());
        assertNull(ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceFallbackWhenBothConstructorsMissing() throws Exception {
        // Null both cached constructors to force the pure‑new‑StackTraceElement path
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        setStaticFinalField(f1, null);
        setStaticFinalField(f2, null);

        // Arrange – normal JSON
        JsonObject json = buildJson(
                "com.example.Zoo",
                "run",
                "Zoo.java",
                77,
                null,
                null,
                null
        );

        // Act
        Object result = factory.newInstance(StackTraceElement.class, json, new DummyResolver());

        // Assert
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.Zoo", ste.getClassName());
        assertEquals("run", ste.getMethodName());
        assertEquals("Zoo.java", ste.getFileName());
        assertEquals(77, ste.getLineNumber());

        // Extra fields are null because we used the fallback constructor
        assertNull(ste.getClassLoaderName());
        assertNull(ste.getModuleName());
        assertNull(ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceHandlesNullLineNumber() throws Exception {
        // Force fallback path by nulling both constructors
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        setStaticFinalField(f1, null);
        setStaticFinalField(f2, null);

        // lineNumber is null – the factory should use -1 per its contract
        JsonObject json = buildJson(
                "com.example.NullLine",
                "method",
                "NullLine.java",
                null,
                null,
                null,
                null
        );

        // Act
        Object result = factory.newInstance(StackTraceElement.class, json, new DummyResolver());

        // Assert
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertEquals("com.example.NullLine", ste.getClassName());
        assertEquals("method", ste.getMethodName());
        assertEquals("NullLine.java", ste.getFileName());
        assertEquals(-1, ste.getLineNumber()); // expected fallback value
    }

    @Test
    public void testIsObjectFinalReturnsTrue() {
        assertTrue(factory.isObjectFinal());
    }

    @Test
    public void testNewInstanceAcceptsNonIntegerNumberForLineNumber() {
        // Use a Double – intValue() will truncate
        JsonObject json = buildJson(
                "com.example.DoubleLine",
                "compute",
                "DoubleLine.java",
                12.9, // Double
                null,
                null,
                null
        );

        Object result = factory.newInstance(StackTraceElement.class, json, new DummyResolver());

        assertTrue(result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // intValue() truncates 12.9 to 12
        assertEquals(12, ste.getLineNumber());
    }
}
