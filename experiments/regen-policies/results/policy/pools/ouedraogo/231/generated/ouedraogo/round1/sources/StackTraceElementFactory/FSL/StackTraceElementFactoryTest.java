package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class StackTraceElementFactoryTest {

    private final StackTraceElementFactory factory = new StackTraceElementFactory();

    /**
     * Helper to create a JsonObject with the given values.
     */
    private JsonObject json(String declaringClass,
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

    /**
     * Verify that the factory creates a StackTraceElement using the 7‑argument constructor
     * (available on JDK 9+). All fields supplied in the JsonObject must be reflected in the
     * resulting StackTraceElement.
     */
    @Test
    public void testNewInstance_usesSevenArgConstructor() {
        String declaringClass = "com.example.MyClass";
        String methodName = "myMethod";
        String fileName = "MyClass.java";
        int lineNumber = 42;
        String classLoaderName = "appClassLoader";
        String moduleName = "my.module";
        String moduleVersion = "1.2.3";

        JsonObject json = json(declaringClass, methodName, fileName, lineNumber,
                               classLoaderName, moduleName, moduleVersion);

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement element = (StackTraceElement) result;

        // Verify the 4 standard fields
        assertEquals(declaringClass, element.getClassName());
        assertEquals(methodName, element.getMethodName());
        assertEquals(fileName, element.getFileName());
        assertEquals(lineNumber, element.getLineNumber());

        // Verify the 3 additional fields that only the 7‑arg constructor can set
        assertEquals(classLoaderName, element.getClassLoaderName());
        assertEquals(moduleName, element.getModuleName());
        assertEquals(moduleVersion, element.getModuleVersion());
    }

    /**
     * When the optional fields are null the 7‑argument constructor is still used,
     * but the corresponding getters must return {@code null}.
     */
    @Test
    public void testNewInstance_NullOptionalFields() {
        String declaringClass = "com.example.Empty";
        String methodName = "emptyMethod";
        String fileName = null;               // file name may be null
        int lineNumber = -1;                  // unknown line number
        // optional fields are null
        String classLoaderName = null;
        String moduleName = null;
        String moduleVersion = null;

        JsonObject json = json(declaringClass, methodName, fileName, lineNumber,
                               classLoaderName, moduleName, moduleVersion);

        Object result = factory.newInstance(StackTraceElement.class, json, null);
        assertTrue(result instanceof StackTraceElement);
        StackTraceElement element = (StackTraceElement) result;

        assertEquals(declaringClass, element.getClassName());
        assertEquals(methodName, element.getMethodName());
        assertNull(element.getFileName());
        assertEquals(lineNumber, element.getLineNumber());

        // The three extra getters must also be null
        assertNull(element.getClassLoaderName());
        assertNull(element.getModuleName());
        assertNull(element.getModuleVersion());
    }

    /**
     * Ensure that {@code isObjectFinal()} returns {@code true} as required by the
     * {@code JsonReader.ClassFactory} contract.
     */
    @Test
    public void testIsObjectFinal() {
        assertTrue("Factory must report object as final", factory.isObjectFinal());
    }

    /**
     * The factory should correctly handle numeric line numbers supplied as any
     * {@link Number} subclass (e.g., {@link Integer}, {@link Long}).
     */
    @Test
    public void testNewInstance_LineNumberVariousNumberTypes() {
        JsonObject jsonInt = json("A", "b", "C.java", Integer.valueOf(10),
                                  "loader", "mod", "v1");
        JsonObject jsonLong = json("A", "b", "C.java", Long.valueOf(20L),
                                   "loader", "mod", "v1");

        StackTraceElement e1 = (StackTraceElement) factory.newInstance(StackTraceElement.class, jsonInt, null);
        StackTraceElement e2 = (StackTraceElement) factory.newInstance(StackTraceElement.class, jsonLong, null);

        assertEquals(10, e1.getLineNumber());
        assertEquals(20, e2.getLineNumber());
    }

    /**
     * Verify that the factory still works when the JSON map contains extra keys that
     * are not used by the factory. Those keys must be ignored and must not affect the
     * created {@link StackTraceElement}.
     */
    @Test
    public void testNewInstance_IgnoresExtraFields() {
        JsonObject json = json("X", "y", "Z.java", 5,
                               "loaderX", "moduleX", "verX");
        // add unrelated entries
        json.put("extra1", "value1");
        json.put("another", 12345);

        StackTraceElement element = (StackTraceElement) factory.newInstance(StackTraceElement.class, json, null);
        assertEquals("X", element.getClassName());
        assertEquals("y", element.getMethodName());
        assertEquals("Z.java", element.getFileName());
        assertEquals(5, element.getLineNumber());

        // extra fields must not influence the result
        assertEquals("loaderX", element.getClassLoaderName());
        assertEquals("moduleX", element.getModuleName());
        assertEquals("verX", element.getModuleVersion());
    }
}
