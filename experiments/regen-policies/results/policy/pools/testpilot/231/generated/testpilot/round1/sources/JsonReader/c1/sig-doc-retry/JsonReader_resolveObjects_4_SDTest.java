package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code resolveObjects(JsonObject, Type)} method of {@link JsonReader}.
 */
public class JsonReader_resolveObjects_4_SDTest {

    /** Simple POJO used for deserialization testing. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for reflective instantiation
        public Person() {}
    }

    /**
     * Creates an instance of {@link JsonReader} using the first available constructor,
     * supplying default values for all parameters (null for reference types, zero/false for primitives).
     */
    private JsonReader createJsonReaderInstance() throws Exception {
        Constructor<?>[] ctors = JsonReader.class.getDeclaredConstructors();
        assertTrue("JsonReader must have at least one constructor", ctors.length > 0);

        Constructor<?> ctor = ctors[0];
        ctor.setAccessible(true);

        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (!p.isPrimitive()) {
                args[i] = null;
            } else if (p == boolean.class) {
                args[i] = false;
            } else if (p == byte.class) {
                args[i] = (byte) 0;
            } else if (p == short.class) {
                args[i] = (short) 0;
            } else if (p == int.class) {
                args[i] = 0;
            } else if (p == long.class) {
                args[i] = 0L;
            } else if (p == float.class) {
                args[i] = 0f;
            } else if (p == double.class) {
                args[i] = 0d;
            } else if (p == char.class) {
                args[i] = '\0';
            } else {
                args[i] = null; // fallback, should never happen
            }
        }

        return (JsonReader) ctor.newInstance(args);
    }

    @Test
    public void testResolveObjects() throws Exception {
        // Build a JsonObject that mimics the JSON representation of a Person.
        JsonObject root = new JsonObject();
        root.put("@type", Person.class.getName()); // type hint for JsonReader
        root.put("name", "Bob");
        root.put("age", 42);

        // Obtain a JsonReader instance (constructor may be non‑public or have parameters).
        JsonReader reader = createJsonReaderInstance();

        // Obtain the protected resolveObjects method.
        Method resolveMethod = JsonReader.class
                .getDeclaredMethod("resolveObjects", JsonObject.class, Type.class);
        resolveMethod.setAccessible(true);

        // Invoke the method with a null rootType so that the @type hint is used.
        Object result = resolveMethod.invoke(reader, root, null);

        // Verify that the result is a Person instance with the expected field values.
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Bob", p.name);
        assertEquals(42, p.age);
    }
}
