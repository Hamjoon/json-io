package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StackTraceElementFactoryTest {

    private Constructor<?> originalConstructor1;
    private Constructor<?> originalConstructor2;

    /**
     * Save the original static constructor references so we can restore them after tests that
     * manipulate the fields via reflection.
     */
    @Before
    public void saveOriginalConstructors() throws Exception {
        Field f1 = StackTraceElementFactory.class.getDeclaredField("constructor1");
        Field f2 = StackTraceElementFactory.class.getDeclaredField("constructor2");
        f1.setAccessible(true);
        f2.setAccessible(true);
        originalConstructor1 = (Constructor<?>) f1.get(null);
        originalConstructor2 = (Constructor<?>) f2.get(null);
    }

    /**
     * Restore the original static constructor references after each test.
     */
    @After
    public void restoreOriginalConstructors() throws Exception {
        setStaticFinalField(StackTraceElementFactory.class, "constructor1", originalConstructor1);
        setStaticFinalField(StackTraceElementFactory.class, "constructor2", originalConstructor2);
    }

    /**
     * Utility method to replace a private static final field via reflection.
     */
    private static void setStaticFinalField(Class<?> target, String fieldName, Object newValue) throws Exception {
        Field field = target.getDeclaredField(fieldName);
        field.setAccessible(true);

        // Remove final modifier
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        field.set(null, newValue);
    }

    /**
     * Helper to create a JsonObject containing all StackTraceElement fields.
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
    public void testIsObjectFinal() {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        assertTrue("Factory should report object as final", factory.isObjectFinal());
    }

    @Test
    public void testNewInstanceUsesSevenArgConstructorWhenAvailable() throws Exception {
        // Arrange – prepare a JsonObject with all fields filled
        String declaringClass = "com.example.MyClass";
        String methodName = "myMethod";
        String fileName = "MyClass.java";
        int lineNumber = 42;
        String classLoaderName = "appClassLoader";
        String moduleName = "my.module";
        String moduleVersion = "1.2.3";

        JsonObject json = createFullJsonObject(
                declaringClass,
                methodName,
                fileName,
                lineNumber,
                classLoaderName,
                moduleName,
                moduleVersion
        );

        StackTraceElementFactory factory = new StackTraceElementFactory();

        // Act – invoke the factory (resolver is not used, pass null)
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // Assert – all fields should be populated correctly
        assertEquals(declaringClass, ste.getClassName());
        assertEquals(methodName, ste.getMethodName());
        assertEquals(fileName, ste.getFileName());
        assertEquals(lineNumber, ste.getLineNumber());

        // JDK 9+ fields – they may be null on older runtimes, but when the 7‑arg constructor is used
        // they should reflect the supplied values.
        assertEquals(classLoaderName, ste.getClassLoaderName());
        assertEquals(moduleName, ste.getModuleName());
        assertEquals(moduleVersion, ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceFallsBackWhenReflectionConstructorsAreNull() throws Exception {
        // Simulate a runtime where both reflective constructors are unavailable
        setStaticFinalField(StackTraceElementFactory.class, "constructor1", null);
        setStaticFinalField(StackTraceElementFactory.class, "constructor2", null);

        // Prepare a JsonObject with only the mandatory 4‑arg fields (others can be null)
        String declaringClass = "org.test.FallbackClass";
        String methodName = "fallbackMethod";
        String fileName = "FallbackClass.java";
        int lineNumber = 100;

        JsonObject json = createFullJsonObject(
                declaringClass,
                methodName,
                fileName,
                lineNumber,
                "ignoredLoader",
                "ignoredModule",
                "ignoredVersion"
        );

        StackTraceElementFactory factory = new StackTraceElementFactory();

        // Act
        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        // Assert – the four core fields must match; the additional JDK‑9 fields are expected to be null
        assertEquals(declaringClass, ste.getClassName());
        assertEquals(methodName, ste.getMethodName());
        assertEquals(fileName, ste.getFileName());
        assertEquals(lineNumber, ste.getLineNumber());

        // The extra fields should be null because the fallback constructor does not set them
        assertNull("ClassLoaderName should be null in fallback", ste.getClassLoaderName());
        assertNull("ModuleName should be null in fallback", ste.getModuleName());
        assertNull("ModuleVersion should be null in fallback", ste.getModuleVersion());
    }

    @Test
    public void testNewInstanceHandlesNullLineNumberGracefully() throws Exception {
        // Force fallback path again
        setStaticFinalField(StackTraceElementFactory.class, "constructor1", null);
        setStaticFinalField(StackTraceElementFactory.class, "constructor2", null);

        // JSON without a lineNumber entry (or with explicit null)
        JsonObject json = new JsonObject();
        json.put(StackTraceElementFactory.DECLARING_CLASS, "org.test.NoLine");
        json.put(StackTraceElementFactory.METHOD_NAME, "noLineMethod");
        json.put(StackTraceElementFactory.FILE_NAME, "NoLine.java");
        json.put(StackTraceElementFactory.LINE_NUMBER, null); // explicit null

        StackTraceElementFactory factory = new StackTraceElementFactory();

        // Act
        StackTraceElement ste = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);

        // Assert – line number should be the fallback value -1
        assertEquals(-1, ste.getLineNumber());
        assertEquals("org.test.NoLine", ste.getClassName());
        assertEquals("noLineMethod", ste.getMethodName());
        assertEquals("NoLine.java", ste.getFileName());

        // Extra fields remain null
        assertNull(ste.getClassLoaderName());
        assertNull(ste.getModuleName());
        assertNull(ste.getModuleVersion());
    }
}
