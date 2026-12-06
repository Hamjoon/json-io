package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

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

    @Test
    public void testResolveObjects() throws Exception {
        // Build a JsonObject that mimics the JSON representation of a Person.
        JsonObject root = new JsonObject();
        root.put("@type", Person.class.getName()); // type hint for JsonReader
        root.put("name", "Bob");
        root.put("age", 42);

        // Create a JsonReader instance via reflection (the no‑arg constructor is protected).
        JsonReader reader = (JsonReader) JsonReader.class
                .getDeclaredConstructor()
                .newInstance();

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
