package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@code Resolver#traverseJsonObject(JsonObject)} method.
 * The test builds a simple {@code JsonObject} that represents a POJO,
 * invokes the resolver and verifies that the resulting Java object
 * is correctly populated.
 */
public class Resolver_traverseJsonObject_5_SBDTest {

    /** Simple POJO used for the test. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by the resolver.
        public Person() {}
    }

    @Test
    public void testTraverseJsonObject() {
        // Build a JsonObject that mimics the structure produced by JsonReader.
        JsonObject json = new JsonObject();
        // The json‑io library uses the special key "@type" to store the fully‑qualified class name.
        json.put("@type", Person.class.getName());
        json.put("name", "Alice");
        json.put("age", 30);

        // Resolve the JsonObject into a concrete Java instance.
        Resolver resolver = Resolver.getResolver();   // use the provided factory method
        Person result = (Person) resolver.traverseJsonObject(json);

        // Verify that the resolver returned a non‑null instance of the expected type.
        assertNotNull("Resolver should return a non‑null object", result);
        assertEquals("Returned object should be of type Person", Person.class, result.getClass());

        // Verify that the fields have been populated correctly.
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
